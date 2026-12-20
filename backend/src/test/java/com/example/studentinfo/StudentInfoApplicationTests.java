package com.example.studentinfo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentInfoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private MockHttpSession loginAs(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private String studentPayload(String studentNo, String name, String email) throws Exception {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("studentNo", studentNo);
        payload.put("name", name);
        payload.put("gender", "男");
        payload.put("major", "人工智能");
        payload.put("grade", 2026);
        payload.put("phone", "13900009999");
        payload.put("email", email);
        payload.put("status", "在读");
        payload.put("remark", "自动化测试");
        return objectMapper.writeValueAsString(payload);
    }

    @Test
    void unauthenticatedRequestReturns401() throws Exception {
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("请先登录"));
    }

    @Test
    void wrongPasswordReturns401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("用户名或密码错误"));
    }

    @Test
    void adminCanLoginAndReadPagedStudents() throws Exception {
        MockHttpSession session = loginAs("admin", "Admin@123");

        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.role").value("ADMIN"));

        mockMvc.perform(get("/api/students?page=1&size=2").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(3))
                .andExpect(jsonPath("$.data.records.length()").value(2));
    }

    @Test
    void requestValidationReturnsFieldErrors() throws Exception {
        MockHttpSession session = loginAs("admin", "Admin@123");

        mockMvc.perform(post("/api/students")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNo\":\"T9002\",\"gender\":\"男\",\"major\":\"人工智能\","
                                + "\"grade\":2026,\"phone\":\"13900009999\",\"email\":\"bad-email\","
                                + "\"status\":\"在读\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.data.name").value("姓名不能为空"))
                .andExpect(jsonPath("$.data.email").value("邮箱格式不正确"));
    }

    @Test
    void viewerIsReadOnly() throws Exception {
        MockHttpSession session = loginAs("viewer", "Viewer@123");

        mockMvc.perform(get("/api/students").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(3));

        mockMvc.perform(post("/api/students")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentPayload("T9001", "越权新增", "viewer@example.com")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.message").value("无权执行该操作"));
    }

    @Test
    void duplicateStudentNumberReturns409() throws Exception {
        MockHttpSession session = loginAs("admin", "Admin@123");

        mockMvc.perform(post("/api/students")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentPayload("2026001", "重复学号", "duplicate@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.message").value("学号已存在"));
    }

    @Test
    void adminCanCreateUpdateAndDeleteStudent() throws Exception {
        MockHttpSession session = loginAs("admin", "Admin@123");

        MvcResult createResult = mockMvc.perform(post("/api/students")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentPayload("T9001", "接口测试学生", "test@example.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("接口测试学生"))
                .andReturn();
        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("data");
        long id = created.get("id").asLong();

        mockMvc.perform(put("/api/students/" + id)
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentPayload("T9001", "接口测试学生-已更新", "test@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("接口测试学生-已更新"));

        mockMvc.perform(delete("/api/students/" + id).session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        mockMvc.perform(get("/api/students/" + id).session(session))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("学生不存在"));
    }
}

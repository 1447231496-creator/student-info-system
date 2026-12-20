package com.example.studentinfo.controller;

import com.example.studentinfo.common.ApiResponse;
import com.example.studentinfo.common.PageResult;
import com.example.studentinfo.dto.StudentRequest;
import com.example.studentinfo.dto.StudentResponse;
import com.example.studentinfo.security.RequireRole;
import com.example.studentinfo.service.StudentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public ApiResponse<PageResult<StudentResponse>> page(
            @RequestParam(name = "page", defaultValue = "1")
            @Min(value = 1, message = "页码必须大于等于1") int page,
            @RequestParam(name = "size", defaultValue = "10")
            @Min(value = 1, message = "每页数量必须大于等于1")
            @Max(value = 50, message = "每页数量不能超过50") int size,
            @RequestParam(name = "keyword", required = false)
            @Size(max = 50, message = "搜索关键字不能超过50个字符") String keyword,
            @RequestParam(name = "major", required = false)
            @Size(max = 50, message = "专业筛选条件不能超过50个字符") String major,
            @RequestParam(name = "status", required = false)
            @Size(max = 20, message = "状态筛选条件不能超过20个字符") String status) {
        return ApiResponse.ok(studentService.page(page, size, keyword, major, status));
    }

    @GetMapping("/{id}")
    public ApiResponse<StudentResponse> get(@PathVariable("id")
                                            @Positive(message = "学生ID必须为正数") Long id) {
        return ApiResponse.ok(studentService.get(id));
    }

    @RequireRole("ADMIN")
    @PostMapping
    public ResponseEntity<ApiResponse<StudentResponse>> create(@Valid @RequestBody StudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(studentService.create(request)));
    }

    @RequireRole("ADMIN")
    @PutMapping("/{id}")
    public ApiResponse<StudentResponse> update(@PathVariable("id")
                                               @Positive(message = "学生ID必须为正数") Long id,
                                               @Valid @RequestBody StudentRequest request) {
        return ApiResponse.ok(studentService.update(id, request));
    }

    @RequireRole("ADMIN")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id")
                                    @Positive(message = "学生ID必须为正数") Long id) {
        studentService.delete(id);
        return ApiResponse.ok(null);
    }
}

package com.example.studentinfo.service;

import com.example.studentinfo.common.BusinessException;
import com.example.studentinfo.common.PageResult;
import com.example.studentinfo.dto.StudentRequest;
import com.example.studentinfo.dto.StudentResponse;
import com.example.studentinfo.entity.Student;
import com.example.studentinfo.mapper.StudentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private static final int MAX_PAGE_SIZE = 50;

    private final StudentMapper studentMapper;

    public StudentService(StudentMapper studentMapper) {
        this.studentMapper = studentMapper;
    }

    @Transactional(readOnly = true)
    public PageResult<StudentResponse> page(int page, int size, String keyword, String major, String status) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        String safeKeyword = normalize(keyword);
        String safeMajor = normalize(major);
        String safeStatus = normalize(status);

        long total = studentMapper.count(safeKeyword, safeMajor, safeStatus);
        long offset = (long) (safePage - 1) * safeSize;
        List<Student> rows = total == 0
                ? List.of()
                : studentMapper.findPage(safeKeyword, safeMajor, safeStatus, offset, safeSize);
        List<StudentResponse> records = rows.stream().map(StudentResponse::from).toList();
        return new PageResult<>(records, total, safePage, safeSize);
    }

    @Transactional(readOnly = true)
    public StudentResponse get(Long id) {
        return StudentResponse.from(requireStudent(id));
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        String studentNo = normalize(request.studentNo());
        if (studentMapper.findByStudentNo(studentNo, null) != null) {
            throw new BusinessException(409, "学号已存在");
        }

        Student student = new Student();
        applyRequest(student, request);
        studentMapper.insert(student);
        return StudentResponse.from(requireStudent(student.getId()));
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        requireStudent(id);
        String studentNo = normalize(request.studentNo());
        if (studentMapper.findByStudentNo(studentNo, id) != null) {
            throw new BusinessException(409, "学号已被其他学生使用");
        }

        Student student = new Student();
        student.setId(id);
        applyRequest(student, request);
        if (studentMapper.update(student) == 0) {
            throw new BusinessException(404, "学生不存在");
        }
        return StudentResponse.from(requireStudent(id));
    }

    @Transactional
    public void delete(Long id) {
        if (studentMapper.deleteById(id) == 0) {
            throw new BusinessException(404, "学生不存在");
        }
    }

    private Student requireStudent(Long id) {
        Student student = studentMapper.findById(id);
        if (student == null) {
            throw new BusinessException(404, "学生不存在");
        }
        return student;
    }

    private void applyRequest(Student student, StudentRequest request) {
        student.setStudentNo(normalize(request.studentNo()));
        student.setName(normalize(request.name()));
        student.setGender(normalize(request.gender()));
        student.setMajor(normalize(request.major()));
        student.setGrade(request.grade());
        student.setPhone(normalize(request.phone()));
        student.setEmail(normalize(request.email()));
        student.setStatus(normalize(request.status()));
        student.setRemark(normalize(request.remark()));
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

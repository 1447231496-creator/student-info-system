package com.example.studentinfo.dto;

import com.example.studentinfo.entity.Student;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record StudentResponse(
        Long id,
        String studentNo,
        String name,
        String gender,
        String major,
        Integer grade,
        String phone,
        String email,
        String status,
        String remark,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
        LocalDateTime createdAt,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
        LocalDateTime updatedAt
) {

    public static StudentResponse from(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getStudentNo(),
                student.getName(),
                student.getGender(),
                student.getMajor(),
                student.getGrade(),
                student.getPhone(),
                student.getEmail(),
                student.getStatus(),
                student.getRemark(),
                student.getCreatedAt(),
                student.getUpdatedAt()
        );
    }
}

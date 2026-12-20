package com.example.studentinfo.mapper;

import com.example.studentinfo.entity.Student;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface StudentMapper {

    long count(@Param("keyword") String keyword,
               @Param("major") String major,
               @Param("status") String status);

    List<Student> findPage(@Param("keyword") String keyword,
                           @Param("major") String major,
                           @Param("status") String status,
                           @Param("offset") long offset,
                           @Param("size") int size);

    Student findById(@Param("id") Long id);

    Student findByStudentNo(@Param("studentNo") String studentNo,
                            @Param("excludeId") Long excludeId);

    int insert(Student student);

    int update(Student student);

    int deleteById(@Param("id") Long id);
}

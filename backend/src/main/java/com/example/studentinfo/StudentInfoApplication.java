package com.example.studentinfo;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.studentinfo.mapper")
public class StudentInfoApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentInfoApplication.class, args);
    }
}

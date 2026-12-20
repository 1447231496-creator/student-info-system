package com.example.studentinfo.mapper;

import com.example.studentinfo.entity.User;
import org.apache.ibatis.annotations.Param;

public interface UserMapper {

    User findByUsername(@Param("username") String username);
}

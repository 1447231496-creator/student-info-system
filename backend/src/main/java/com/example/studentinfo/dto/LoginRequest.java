package com.example.studentinfo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "用户名不能为空")
        @Size(max = 30, message = "用户名不能超过30个字符")
        String username,

        @NotBlank(message = "密码不能为空")
        @Size(max = 100, message = "密码不能超过100个字符")
        String password
) {
}

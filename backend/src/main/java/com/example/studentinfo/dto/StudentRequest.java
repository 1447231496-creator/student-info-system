package com.example.studentinfo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record StudentRequest(
        @NotBlank(message = "学号不能为空")
        @Pattern(regexp = "^[A-Za-z0-9-]{4,20}$", message = "学号应为4-20位字母、数字或短横线")
        String studentNo,

        @NotBlank(message = "姓名不能为空")
        @Size(max = 50, message = "姓名不能超过50个字符")
        String name,

        @NotBlank(message = "请选择性别")
        @Pattern(regexp = "男|女", message = "性别只能为男或女")
        String gender,

        @NotBlank(message = "专业不能为空")
        @Size(max = 50, message = "专业不能超过50个字符")
        String major,

        @NotNull(message = "年级不能为空")
        @Min(value = 2000, message = "年级不合法")
        @Max(value = 2100, message = "年级不合法")
        Integer grade,

        @NotBlank(message = "手机号不能为空")
        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
        String phone,

        @NotBlank(message = "邮箱不能为空")
        @Email(message = "邮箱格式不正确")
        @Size(max = 100, message = "邮箱不能超过100个字符")
        String email,

        @NotBlank(message = "请选择状态")
        @Pattern(regexp = "在读|休学|毕业", message = "状态只能为在读、休学或毕业")
        String status,

        @Size(max = 200, message = "备注不能超过200个字符")
        String remark
) {
}

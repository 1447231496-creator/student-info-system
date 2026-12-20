package com.example.studentinfo.dto;

import com.example.studentinfo.security.SessionUser;

public record UserResponse(Long id, String username, String displayName, String role) {

    public static UserResponse from(SessionUser user) {
        return new UserResponse(user.id(), user.username(), user.displayName(), user.role());
    }
}

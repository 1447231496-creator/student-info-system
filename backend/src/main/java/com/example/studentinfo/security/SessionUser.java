package com.example.studentinfo.security;

import java.io.Serializable;

/**
 * The minimum user information stored in the HTTP session.
 */
public record SessionUser(Long id, String username, String displayName, String role) implements Serializable {

    public static final String SESSION_KEY = "STUDENT_INFO_LOGIN_USER";
}

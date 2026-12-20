package com.example.studentinfo.controller;

import com.example.studentinfo.common.ApiResponse;
import com.example.studentinfo.common.BusinessException;
import com.example.studentinfo.dto.LoginRequest;
import com.example.studentinfo.dto.UserResponse;
import com.example.studentinfo.security.SessionUser;
import com.example.studentinfo.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<UserResponse> login(@Valid @RequestBody LoginRequest request,
                                           HttpServletRequest httpRequest) {
        SessionUser sessionUser = authService.authenticate(request);

        // Rotate the session id on privilege change to reduce session fixation risk.
        HttpSession oldSession = httpRequest.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(SessionUser.SESSION_KEY, sessionUser);
        return ApiResponse.ok(UserResponse.from(sessionUser));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ApiResponse.ok(null);
    }

    @GetMapping("/me")
    public ApiResponse<UserResponse> me(HttpSession session) {
        SessionUser user = (SessionUser) session.getAttribute(SessionUser.SESSION_KEY);
        if (user == null) {
            throw new BusinessException(401, "请先登录");
        }
        return ApiResponse.ok(UserResponse.from(user));
    }
}

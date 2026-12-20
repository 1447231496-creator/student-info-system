package com.example.studentinfo.service;

import com.example.studentinfo.common.BusinessException;
import com.example.studentinfo.dto.LoginRequest;
import com.example.studentinfo.entity.User;
import com.example.studentinfo.mapper.UserMapper;
import com.example.studentinfo.security.SessionUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public SessionUser authenticate(LoginRequest request) {
        String username = request.username().trim();
        User user = userMapper.findByUsername(username);
        if (user == null
                || !Boolean.TRUE.equals(user.getEnabled())
                || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            log.debug("Login rejected for username={}", username);
            // Do not reveal whether the username exists or the account is disabled.
            throw new BusinessException(401, "用户名或密码错误");
        }
        return new SessionUser(user.getId(), user.getUsername(), user.getDisplayName(), user.getRole());
    }
}

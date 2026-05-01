package com.ecommerce.auth_service.service;


import com.ecommerce.auth_service.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final JwtUtil jwtUtil;

    public String login(String username, String password) {

        // 🔥 TEMP (demo login)
        if ("admin".equals(username) && "1234".equals(password)) {
            return jwtUtil.generateToken(username);
        }

        throw new RuntimeException("Invalid credentials");
    }
}
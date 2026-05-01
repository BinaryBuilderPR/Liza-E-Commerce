package com.ecommerce.auth_service.controller;


import com.ecommerce.auth_service.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService service;

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> request) {

        String token = service.login(
                request.get("username"),
                request.get("password")
        );

        return Map.of("token", token);
    }
}
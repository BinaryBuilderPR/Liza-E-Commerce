package com.ecommerce.auth_service.service;

import com.ecommerce.auth_service.client.CustomerClient;
import com.ecommerce.auth_service.dto.CustomerResponse;
import com.ecommerce.auth_service.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import feign.FeignException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final JwtUtil jwtUtil;
    private final CustomerClient customerClient;
    private final BCryptPasswordEncoder passwordEncoder;

    public String login(String username, String password) {

        CustomerResponse customer;

        try {
            customer = customerClient.getByEmail(username, "true");
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Customer service error"
            );
        }

        // 🔐 BCrypt password check
        if (!passwordEncoder.matches(password, customer.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid credentials"
            );
        }

        return jwtUtil.generateToken(
        customer.getEmail(),
        customer.getRole()
        );
    }
}
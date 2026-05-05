package com.ecommerce.auth_service.dto;


import lombok.*;

@Data
public class CustomerResponse {
    private String id;
    private String name;
    private String email;
    private String password;
    private String role;
}
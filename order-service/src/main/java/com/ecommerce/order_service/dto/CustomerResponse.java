package com.ecommerce.order_service.dto;

import lombok.Data;

@Data
public class CustomerResponse {
    private String id;
    private String name;
    private String email;
    // private String password; // 🔥 add this
}
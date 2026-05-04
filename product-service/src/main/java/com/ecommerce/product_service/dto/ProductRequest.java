package com.ecommerce.product_service.dto;

import lombok.Data;

@Data
public class ProductRequest {
    private String name;
    private double price;
    private int stock; // ✅ user provides stock
}
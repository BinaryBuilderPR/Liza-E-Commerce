package com.ecommerce.cart_service.dto;

import lombok.Data;

@Data
public class ProductResponse {
    private String id;
    private String name;
    private double price;
}

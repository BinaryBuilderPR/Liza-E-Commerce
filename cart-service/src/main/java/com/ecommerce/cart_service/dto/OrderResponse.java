package com.ecommerce.cart_service.dto;

import lombok.Data;

import java.util.List;

@Data
public class OrderResponse {
    private String id;
    private String customerId;
    private List<OrderItem> items;
    private double totalAmount;
    private String status;
}

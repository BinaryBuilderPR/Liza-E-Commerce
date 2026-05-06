package com.ecommerce.cart_service.dto;

import lombok.Data;

@Data
public class AddCartItemRequest {
    private String productId;
    private int quantity;
}

package com.ecommerce.product_service.dto;

import com.ecommerce.product_service.model.Cart;
import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderRequest {
    private String userId;
    private List<Cart> items;
}
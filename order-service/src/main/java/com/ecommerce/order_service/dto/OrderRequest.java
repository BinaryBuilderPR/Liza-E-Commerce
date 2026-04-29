package com.ecommerce.order_service.dto;


import com.ecommerce.order_service.model.OrderItem;
import lombok.*;

import java.util.List;

@Data
public class OrderRequest {
    private String customerId;
    private List<OrderItem> items;
}
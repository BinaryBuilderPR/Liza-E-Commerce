package com.ecommerce.product_service.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Document(collection = "cart")
public class Cart {

    @Id
    private String id;

    private String userId;     // ✅ IMPORTANT
    private String productId;
    private int quantity;
}
package com.ecommerce.product_service.client;

import com.ecommerce.product_service.dto.OrderRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class OrderClient {

    private final RestTemplate restTemplate;

    public void createOrder(OrderRequest request) {
        restTemplate.postForObject(
                "http://localhost:8085/orders",
                request,
                String.class
        );
    }
}
package com.ecommerce.order_service.controller;


import com.ecommerce.order_service.dto.OrderRequest;
import com.ecommerce.order_service.model.Order;
import com.ecommerce.order_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService service;

    @PostMapping
    public Order placeOrder(
            @RequestBody OrderRequest request,
            @RequestHeader("X-User-Email") String email
    ) {
        return service.placeOrder(request, email);
    }
}

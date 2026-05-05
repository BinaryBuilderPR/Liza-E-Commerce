package com.ecommerce.order_service.service;

import com.ecommerce.order_service.client.CustomerClient;
import com.ecommerce.order_service.client.ProductClient;
import com.ecommerce.order_service.dto.CustomerResponse;
import com.ecommerce.order_service.dto.OrderRequest;
import com.ecommerce.order_service.dto.ProductResponse;
import com.ecommerce.order_service.model.Order;
import com.ecommerce.order_service.model.OrderItem;
import com.ecommerce.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository repository;
    private final CustomerClient customerClient;
    private final ProductClient productClient;

    public Order placeOrder(OrderRequest request, String email) {

        // ✅ 1. Fetch customer using email
        CustomerResponse customer = customerClient.getByEmail(email);

        double totalAmount = 0;

        // ✅ 2. Loop through items and calculate total
        for (OrderItem item : request.getItems()) {

            ProductResponse product = productClient.getProduct(item.getProductId());

            // 🔥 Validate stock
            if (product.getStock() < item.getQuantity()) {
                throw new RuntimeException("Not enough stock for product: " + product.getName());
            }

            totalAmount += product.getPrice() * item.getQuantity();
        }

        // ✅ 3. Create Order
        Order order = Order.builder()
                .customerId(customer.getId())
                .items(request.getItems())
                .totalAmount(totalAmount)
                .status("PLACED")
                .build();

        // ✅ 4. Save in DB
        return repository.save(order);
    }
}
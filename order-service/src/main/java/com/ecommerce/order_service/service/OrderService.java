package com.ecommerce.order_service.service;

import com.ecommerce.order_service.client.CustomerClient;
import com.ecommerce.order_service.client.InventoryClient;
import com.ecommerce.order_service.client.ProductClient;
import com.ecommerce.order_service.dto.CustomerResponse;
import com.ecommerce.order_service.dto.OrderRequest;
import com.ecommerce.order_service.dto.ProductResponse;
import com.ecommerce.order_service.model.Order;
import com.ecommerce.order_service.model.OrderItem;
import com.ecommerce.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository repository;
    private final CustomerClient customerClient;
    private final ProductClient productClient;
    private final InventoryClient inventoryClient;

    public Order placeOrder(OrderRequest request, String email) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order must contain at least one item");
        }

        CustomerResponse customer = customerClient.getByEmail(email, "true");
        double totalAmount = 0;

        for (OrderItem item : request.getItems()) {
            if (item.getQuantity() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be greater than 0");
            }

            ProductResponse product = productClient.getProduct(item.getProductId());

            if (!inventoryClient.isInStock(item.getProductId(), item.getQuantity())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Not enough stock for product: " + product.getName()
                );
            }

            totalAmount += product.getPrice() * item.getQuantity();
        }

        Order order = Order.builder()
                .customerId(customer.getId())
                .items(request.getItems())
                .totalAmount(totalAmount)
                .status("PENDING")
                .build();

        Order savedOrder = repository.save(order);

        for (OrderItem item : request.getItems()) {
            inventoryClient.reduceStock(item.getProductId(), item.getQuantity());
        }

        savedOrder.setStatus("CONFIRMED");
        return repository.save(savedOrder);
    }
}

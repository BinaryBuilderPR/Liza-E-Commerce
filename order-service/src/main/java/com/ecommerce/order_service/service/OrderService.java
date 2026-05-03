package com.ecommerce.order_service.service;


import com.ecommerce.order_service.client.ProductClient;
import com.ecommerce.order_service.client.CustomerClient;
import com.ecommerce.order_service.client.InventoryClient;
import com.ecommerce.order_service.dto.CustomerResponse;
import com.ecommerce.order_service.dto.OrderRequest;
import com.ecommerce.order_service.dto.ProductResponse;
import com.ecommerce.order_service.model.Order;
import com.ecommerce.order_service.model.OrderItem;
import com.ecommerce.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository repository;
    private final ProductClient productClient;
    private final CustomerClient customerClient;
    private final InventoryClient inventoryClient;

    public Order placeOrder(OrderRequest request, String email) {

        // 🔥 STEP 1: Validate customer
        CustomerResponse customer;

        try {
            customer = customerClient.getByEmail(email);
        } catch (Exception e) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Customer not found"
            );
}
        
        if (customer == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Customer not found"
            );
        }

        // 🔥 STEP 2: Validate products + calculate total
        double totalAmount = 0;

        for (OrderItem item : request.getItems()) {

        // 🔹 Product validation
        ProductResponse product = productClient.getProduct(item.getProductId());

        if (product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }

        // 🔥 STEP A: Check stock
        boolean inStock = inventoryClient.checkStock(
                item.getProductId(),
                item.getQuantity()
        );

        if (!inStock) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Product out of stock"
            );
        }

        // 🔥 STEP B: Reduce stock
        inventoryClient.reduceStock(
                item.getProductId(),
                item.getQuantity()
        );

        // 🔹 Calculate price
        totalAmount += product.getPrice() * item.getQuantity();
    }

        // 🔥 STEP 3: Create order
        Order order = Order.builder()
                .customerId(request.getCustomerId())
                .items(request.getItems())
                .totalAmount(totalAmount)
                .status("CREATED")
                .build();

        return repository.save(order);
    }
}
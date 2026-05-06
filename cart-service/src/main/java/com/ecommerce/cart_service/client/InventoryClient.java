package com.ecommerce.cart_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "inventory-service", url = "http://localhost:8084")
public interface InventoryClient {

    @GetMapping("/inventory/check/{productId}/{quantity}")
    boolean isInStock(@PathVariable String productId, @PathVariable int quantity);
}

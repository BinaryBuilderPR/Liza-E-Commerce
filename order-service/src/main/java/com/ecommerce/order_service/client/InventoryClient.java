package com.ecommerce.order_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "inventory-service", url = "http://localhost:8084")
public interface InventoryClient {

    @GetMapping("/inventory/check/{productId}/{quantity}")
    boolean isInStock(@PathVariable String productId, @PathVariable int quantity);

    @PutMapping("/inventory/reduce/{productId}/{quantity}")
    String reduceStock(@PathVariable String productId, @PathVariable int quantity);
}

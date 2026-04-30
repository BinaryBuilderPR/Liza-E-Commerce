package com.ecommerce.order_service.client;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "inventory-service", url = "http://localhost:8084")
public interface InventoryClient {

    @GetMapping("/inventory/check/{productId}/{quantity}")
    boolean checkStock(@PathVariable String productId,
                       @PathVariable int quantity);

    @PutMapping("/inventory/reduce/{productId}/{quantity}")
    void reduceStock(@PathVariable String productId,
                     @PathVariable int quantity);
}
package com.ecommerce.product_service.client;

import com.ecommerce.product_service.dto.InventoryRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "inventory-service", url = "http://localhost:8084")
public interface InventoryClient {

    @PostMapping("/inventory")
    void createInventory(@RequestBody InventoryRequest request);

    @PutMapping("/inventory/{productId}")
    void updateInventory(@PathVariable String productId, @RequestBody InventoryRequest request);

    @DeleteMapping("/inventory/{productId}")
    void deleteInventory(@PathVariable String productId);
}

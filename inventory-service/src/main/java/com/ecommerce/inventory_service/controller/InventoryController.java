package com.ecommerce.inventory_service.controller;


import com.ecommerce.inventory_service.model.Inventory;
import com.ecommerce.inventory_service.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService service;
    

    @GetMapping("/check/{productId}/{quantity}")
    public boolean checkStock(@PathVariable String productId,
                             @PathVariable int quantity) {
        return service.isInStock(productId, quantity);
    }

    @GetMapping("/{productId}")
    public Inventory getInventory(@PathVariable String productId) {
        return service.getByProductId(productId);
    }

    @PutMapping("/reduce/{productId}/{quantity}")
    public String reduceStock(@PathVariable String productId,
                            @PathVariable int quantity) {
        service.reduceStock(productId, quantity);
        return "Stock reduced successfully";
    }
}
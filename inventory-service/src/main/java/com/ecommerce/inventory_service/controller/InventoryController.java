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

    @PostMapping
    public Inventory saveInventory(@RequestBody Inventory inventory) {
        return service.saveOrUpdate(inventory);
    }

    @PutMapping("/{productId}")
    public Inventory updateInventory(@PathVariable String productId,
                                     @RequestBody Inventory inventory) {
        inventory.setProductId(productId);
        return service.saveOrUpdate(inventory);
    }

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

    @DeleteMapping("/{productId}")
    public String deleteInventory(@PathVariable String productId) {
        service.deleteByProductId(productId);
        return "Inventory deleted successfully";
    }
}

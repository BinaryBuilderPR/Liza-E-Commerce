package com.ecommerce.product_service.controller;

import com.ecommerce.product_service.dto.ProductRequest;
import com.ecommerce.product_service.model.Product;
import com.ecommerce.product_service.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;

    // Create Product
    @PostMapping
    public Product create(
            @RequestBody ProductRequest request,
            @RequestHeader("X-User-Role") String role
    ) {
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("Access denied: ADMIN only");
        }
        return service.create(request);
    }

    // Get All Products
    @GetMapping
    public List<Product> getAll() {
        return service.getAll();
    }

    // Get Product by ID
    @GetMapping("/{id}")
    public Product getById(@PathVariable String id) {
        return service.getById(id);
    }

    // Update Product
    @PutMapping("/{id}")
    public Product update(
            @PathVariable String id,
            @RequestBody ProductRequest request,
            @RequestHeader("X-User-Role") String role
    ) {
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("Access denied: ADMIN only");
        }
        return service.update(id, request);
    }

    // Delete Product
    @DeleteMapping("/{id}")
    public String delete(
            @PathVariable String id,
            @RequestHeader("X-User-Role") String role
    ) {
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("Access denied: ADMIN only");
        }

        service.delete(id);
        return "Product deleted successfully";
    }
}

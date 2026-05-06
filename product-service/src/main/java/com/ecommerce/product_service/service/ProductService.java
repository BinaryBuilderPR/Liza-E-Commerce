package com.ecommerce.product_service.service;

import com.ecommerce.product_service.client.InventoryClient;
import com.ecommerce.product_service.dto.InventoryRequest;
import com.ecommerce.product_service.dto.ProductRequest;
import com.ecommerce.product_service.model.Product;
import com.ecommerce.product_service.repository.ProductRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository repository;
    private final InventoryClient inventoryClient;

    public Product create(ProductRequest request) {
        validateProductRequest(request, true);

        Product product = Product.builder()
                .name(request.getName())
                .price(request.getPrice())
                .build();

        Product savedProduct = repository.save(product);

        try {
            inventoryClient.createInventory(new InventoryRequest(savedProduct.getId(), request.getStock()));
            return savedProduct;
        } catch (FeignException ex) {
            repository.deleteById(savedProduct.getId());
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Product was not created because inventory could not be created"
            );
        }
    }

    public List<Product> getAll() {
        return repository.findAll();
    }

    public Product getById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public Product update(String id, ProductRequest updated) {
        validateProductRequest(updated, false);

        Product p = getById(id);

        p.setName(updated.getName());
        p.setPrice(updated.getPrice());

        Product savedProduct = repository.save(p);

        if (updated.getStock() != null) {
            inventoryClient.updateInventory(id, new InventoryRequest(id, updated.getStock()));
        }

        return savedProduct;
    }

    public void delete(String id) {
        repository.deleteById(id);
        inventoryClient.deleteInventory(id);
    }

    private void validateProductRequest(ProductRequest request, boolean stockRequired) {
        if (request.getName() == null || request.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product name is required");
        }

        if (request.getPrice() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product price cannot be negative");
        }

        if (stockRequired && request.getStock() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock is required");
        }

        if (request.getStock() != null && request.getStock() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock cannot be negative");
        }
    }
}

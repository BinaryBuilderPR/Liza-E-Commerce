package com.ecommerce.product_service.controller;

import com.ecommerce.product_service.model.*;
import com.ecommerce.product_service.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    // ✅ ADD TO CART (USER BASED)
    @PostMapping
    public String addToCart(@RequestParam String userId,
                           @RequestParam String productId,
                           @RequestParam int quantity) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getStock() < quantity) {
            throw new RuntimeException("Not enough stock");
        }

        // ✅ check if already exists in cart
        Cart existing = cartRepository
                .findByUserIdAndProductId(userId, productId)
                .orElse(null);

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            cartRepository.save(existing);
        } else {
            Cart cart = Cart.builder()
                    .userId(userId)
                    .productId(productId)
                    .quantity(quantity)
                    .build();

            cartRepository.save(cart);
        }

        // ✅ reduce stock
        product.setStock(product.getStock() - quantity);
        productRepository.save(product);

        return "Added to cart";
    }

    // ✅ VIEW USER CART
    @GetMapping("/{userId}")
    public List<Cart> viewCart(@PathVariable String userId) {
        return cartRepository.findByUserId(userId);
    }

    // ✅ REMOVE ITEM
    @DeleteMapping("/{cartId}")
    public String remove(@PathVariable String cartId) {
        cartRepository.deleteById(cartId);
        return "Removed";
    }

    // ✅ CHECKOUT
    @PostMapping("/checkout/{userId}")
    public String checkout(@PathVariable String userId) {

        List<Cart> cartItems = cartRepository.findByUserId(userId);

        if (cartItems.isEmpty()) {
            return "Cart is empty";
        }

        cartRepository.deleteAll(cartItems);

        return "Order placed successfully";
    }
}
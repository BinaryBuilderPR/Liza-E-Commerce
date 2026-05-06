package com.ecommerce.cart_service.controller;

import com.ecommerce.cart_service.dto.AddCartItemRequest;
import com.ecommerce.cart_service.dto.CartResponse;
import com.ecommerce.cart_service.dto.OrderResponse;
import com.ecommerce.cart_service.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService service;

    @PostMapping
    public CartResponse addToCart(@RequestHeader("X-User-Email") String userEmail,
                                  @RequestBody(required = false) AddCartItemRequest request,
                                  @RequestParam(required = false) String productId,
                                  @RequestParam(required = false) Integer quantity) {
        AddCartItemRequest cartRequest = request != null ? request : new AddCartItemRequest();

        if (cartRequest.getProductId() == null) {
            cartRequest.setProductId(productId);
        }

        if (cartRequest.getQuantity() == 0 && quantity != null) {
            cartRequest.setQuantity(quantity);
        }

        return service.addToCart(userEmail, cartRequest);
    }

    @GetMapping
    public List<CartResponse> viewCart(@RequestHeader("X-User-Email") String userEmail) {
        return service.getCart(userEmail);
    }

    @DeleteMapping("/{cartItemId}")
    public String remove(@RequestHeader("X-User-Email") String userEmail,
                         @PathVariable String cartItemId) {
        service.removeItem(userEmail, cartItemId);
        return "Removed";
    }

    @DeleteMapping
    public String clear(@RequestHeader("X-User-Email") String userEmail) {
        service.clearCart(userEmail);
        return "Cart cleared";
    }

    @PostMapping("/checkout")
    public OrderResponse checkout(@RequestHeader("X-User-Email") String userEmail) {
        return service.checkout(userEmail);
    }
}

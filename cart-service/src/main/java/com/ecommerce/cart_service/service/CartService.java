package com.ecommerce.cart_service.service;

import com.ecommerce.cart_service.client.InventoryClient;
import com.ecommerce.cart_service.client.OrderClient;
import com.ecommerce.cart_service.client.ProductClient;
import com.ecommerce.cart_service.dto.AddCartItemRequest;
import com.ecommerce.cart_service.dto.CartResponse;
import com.ecommerce.cart_service.dto.OrderItem;
import com.ecommerce.cart_service.dto.OrderRequest;
import com.ecommerce.cart_service.dto.OrderResponse;
import com.ecommerce.cart_service.dto.ProductResponse;
import com.ecommerce.cart_service.model.CartItem;
import com.ecommerce.cart_service.repository.CartRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductClient productClient;
    private final InventoryClient inventoryClient;
    private final OrderClient orderClient;

    public CartResponse addToCart(String userEmail, AddCartItemRequest request) {
        validateRequest(request);

        ProductResponse product = productClient.getProduct(request.getProductId());
        CartItem cartItem = cartRepository
                .findByUserIdAndProductId(userEmail, request.getProductId())
                .orElse(CartItem.builder()
                        .userId(userEmail)
                        .productId(request.getProductId())
                        .quantity(0)
                        .build());

        int newQuantity = cartItem.getQuantity() + request.getQuantity();
        ensureInStock(product, newQuantity);

        cartItem.setQuantity(newQuantity);
        return toResponse(cartRepository.save(cartItem), product);
    }

    public List<CartResponse> getCart(String userEmail) {
        return cartRepository.findByUserId(userEmail)
                .stream()
                .map(item -> toResponse(item, productClient.getProduct(item.getProductId())))
                .toList();
    }

    public void removeItem(String userEmail, String cartItemId) {
        CartItem item = cartRepository.findById(cartItemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found"));

        if (!userEmail.equals(item.getUserId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot remove another user's cart item");
        }

        cartRepository.delete(item);
    }

    public void clearCart(String userEmail) {
        cartRepository.deleteAll(cartRepository.findByUserId(userEmail));
    }

    public OrderResponse checkout(String userEmail) {
        List<CartItem> cartItems = cartRepository.findByUserId(userEmail);

        if (cartItems.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart is empty");
        }

        OrderRequest orderRequest = OrderRequest.builder()
                .items(cartItems.stream()
                        .map(item -> new OrderItem(item.getProductId(), item.getQuantity()))
                        .toList())
                .build();

        try {
            OrderResponse order = orderClient.createOrder(orderRequest, userEmail);
            cartRepository.deleteAll(cartItems);
            return order;
        } catch (FeignException ex) {
            HttpStatus status = HttpStatus.resolve(ex.status());
            throw new ResponseStatusException(
                    status != null ? status : HttpStatus.BAD_GATEWAY,
                    ex.contentUTF8()
            );
        }
    }

    private void validateRequest(AddCartItemRequest request) {
        if (request.getProductId() == null || request.getProductId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product id is required");
        }

        if (request.getQuantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be greater than 0");
        }
    }

    private void ensureInStock(ProductResponse product, int quantity) {
        if (!inventoryClient.isInStock(product.getId(), quantity)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Not enough stock for product: " + product.getName()
            );
        }
    }

    private CartResponse toResponse(CartItem item, ProductResponse product) {
        return CartResponse.builder()
                .id(item.getId())
                .productId(item.getProductId())
                .productName(product.getName())
                .price(product.getPrice())
                .quantity(item.getQuantity())
                .totalPrice(product.getPrice() * item.getQuantity())
                .build();
    }
}

package com.ecommerce.cart.controller;

import com.ecommerce.cart.dto.AddCartItemRequest;
import com.ecommerce.cart.dto.CartResponse;
import com.ecommerce.cart.dto.UpdateCartItemRequest;
import com.ecommerce.cart.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/{customerId}")
    public ResponseEntity<CartResponse> getOrCreateCart(@PathVariable Long customerId) {
        CartResponse response = cartService.getOrCreateCart(customerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<CartResponse> getCart(@PathVariable Long customerId) {
        return ResponseEntity.ok(cartService.getCart(customerId));
    }

    @PostMapping("/{customerId}/items")
    public ResponseEntity<CartResponse> addItemToCart(
            @PathVariable Long customerId,
            @Valid @RequestBody AddCartItemRequest addCartItemRequest){
        CartResponse cartResponse = cartService.addItemToCart(customerId, addCartItemRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(cartResponse);
    }

    // Update cart item quantity
    @PutMapping("/{customerId}/items/{itemId}")
    public ResponseEntity<CartResponse> updateCartItem(
            @PathVariable Long customerId,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateCartItemRequest request
    ) {
        return ResponseEntity.ok(
                cartService.updateCartItem(customerId, itemId, request)
        );
    }

    // Remove one item from cart
    @DeleteMapping("/{customerId}/items/{itemId}")
    public ResponseEntity<CartResponse> removeCartItem(
            @PathVariable Long customerId,
            @PathVariable Long itemId
    ) {
        return ResponseEntity.ok(
                cartService.removeCartItem(customerId, itemId)
        );
    }

    // Clear all items from cart
    @DeleteMapping("/{customerId}/items")
    public ResponseEntity<CartResponse> clearCart(
            @PathVariable Long customerId
    ) {
        return ResponseEntity.ok(
                cartService.clearCart(customerId)
        );
    }

}
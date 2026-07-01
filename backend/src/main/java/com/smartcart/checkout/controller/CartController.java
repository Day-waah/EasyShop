package com.smartcart.checkout.controller;

import com.smartcart.checkout.dto.CartDto;
import com.smartcart.checkout.dto.CartItemRequest;
import com.smartcart.checkout.model.User;
import com.smartcart.checkout.service.CartService;
import com.smartcart.checkout.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<CartDto> getCart() {
        User user = userService.getCurrentUser();
        CartDto cart = cartService.getCartDtoForUser(user);
        return ResponseEntity.ok(cart);
    }

    @PostMapping("/items")
    public ResponseEntity<CartDto> addItemToCart(@Valid @RequestBody CartItemRequest request) {
        User user = userService.getCurrentUser();
        CartDto cart = cartService.addItemToCart(user, request.getProductId(), request.getQuantity());
        return ResponseEntity.ok(cart);
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartDto> updateItemQuantity(
            @PathVariable UUID itemId,
            @RequestParam("quantity") Integer quantity) {
        User user = userService.getCurrentUser();
        CartDto cart = cartService.updateCartItemQuantity(user, itemId, quantity);
        return ResponseEntity.ok(cart);
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<CartDto> removeItemFromCart(@PathVariable UUID itemId) {
        User user = userService.getCurrentUser();
        CartDto cart = cartService.removeItemFromCart(user, itemId);
        return ResponseEntity.ok(cart);
    }

    @DeleteMapping
    public ResponseEntity<CartDto> clearCart() {
        User user = userService.getCurrentUser();
        CartDto cart = cartService.clearCart(user);
        return ResponseEntity.ok(cart);
    }
}

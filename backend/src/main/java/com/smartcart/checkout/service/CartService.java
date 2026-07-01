package com.smartcart.checkout.service;

import com.smartcart.checkout.dto.CartDto;
import com.smartcart.checkout.model.Cart;
import com.smartcart.checkout.model.User;

import java.util.UUID;

public interface CartService {
    Cart getOrCreateActiveCartForUser(User user);
    CartDto getCartDtoForUser(User user);
    CartDto addItemToCart(User user, UUID productId, Integer quantity);
    CartDto updateCartItemQuantity(User user, UUID itemId, Integer quantity);
    CartDto removeItemFromCart(User user, UUID itemId);
    CartDto clearCart(User user);
    Cart lockCart(UUID cartId);
}

package com.smartcart.checkout.service;

import com.smartcart.checkout.dto.WishlistDto;
import com.smartcart.checkout.model.User;

import java.util.List;
import java.util.UUID;

public interface WishlistService {
    List<WishlistDto> getWishlistForUser(User user);
    WishlistDto addToWishlist(User user, UUID productId);
    void removeFromWishlist(User user, UUID wishlistId);
    boolean isProductInWishlist(User user, UUID productId);
}

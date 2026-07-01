package com.smartcart.checkout.controller;

import com.smartcart.checkout.dto.WishlistDto;
import com.smartcart.checkout.dto.WishlistRequest;
import com.smartcart.checkout.model.User;
import com.smartcart.checkout.service.UserService;
import com.smartcart.checkout.service.WishlistService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

    @Autowired
    private WishlistService wishlistService;

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<WishlistDto>> getWishlist() {
        User user = userService.getCurrentUser();
        List<WishlistDto> wishlist = wishlistService.getWishlistForUser(user);
        return ResponseEntity.ok(wishlist);
    }

    @PostMapping
    public ResponseEntity<WishlistDto> addToWishlist(@Valid @RequestBody WishlistRequest request) {
        User user = userService.getCurrentUser();
        WishlistDto created = wishlistService.addToWishlist(user, request.getProductId());
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @DeleteMapping("/{wishlistId}")
    public ResponseEntity<Void> removeFromWishlist(@PathVariable UUID wishlistId) {
        User user = userService.getCurrentUser();
        wishlistService.removeFromWishlist(user, wishlistId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/check/{productId}")
    public ResponseEntity<Boolean> isProductInWishlist(@PathVariable UUID productId) {
        User user = userService.getCurrentUser();
        boolean inWishlist = wishlistService.isProductInWishlist(user, productId);
        return ResponseEntity.ok(inWishlist);
    }
}

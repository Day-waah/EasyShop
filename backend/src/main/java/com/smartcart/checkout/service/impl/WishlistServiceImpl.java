package com.smartcart.checkout.service.impl;

import com.smartcart.checkout.dto.ProductDto;
import com.smartcart.checkout.dto.WishlistDto;
import com.smartcart.checkout.exception.BadRequestException;
import com.smartcart.checkout.exception.ResourceNotFoundException;
import com.smartcart.checkout.model.Product;
import com.smartcart.checkout.model.User;
import com.smartcart.checkout.model.WishlistItem;
import com.smartcart.checkout.repository.ProductRepository;
import com.smartcart.checkout.repository.WishlistRepository;
import com.smartcart.checkout.service.WishlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class WishlistServiceImpl implements WishlistService {

    @Autowired
    private WishlistRepository wishlistRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    @Transactional(readOnly = true)
    public List<WishlistDto> getWishlistForUser(User user) {
        List<WishlistItem> items = wishlistRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        return items.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public WishlistDto addToWishlist(User user, UUID productId) {
        if (wishlistRepository.existsByUserIdAndProductId(user.getId(), productId)) {
            throw new BadRequestException("Product is already in your wishlist");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));

        WishlistItem item = WishlistItem.builder()
                .user(user)
                .product(product)
                .build();

        return convertToDto(wishlistRepository.save(item));
    }

    @Override
    @Transactional
    public void removeFromWishlist(User user, UUID wishlistId) {
        WishlistItem item = wishlistRepository.findById(wishlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist item not found with ID: " + wishlistId));

        if (!item.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Wishlist item does not belong to your account");
        }

        wishlistRepository.delete(item);
    }

    @Override
    public boolean isProductInWishlist(User user, UUID productId) {
        return wishlistRepository.existsByUserIdAndProductId(user.getId(), productId);
    }

    private WishlistDto convertToDto(WishlistItem item) {
        Product product = item.getProduct();
        ProductDto productDto = ProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .barcode(product.getBarcode())
                .weightGrams(product.getWeightGrams())
                .imageUrl(product.getImageUrl())
                .category(product.getCategory())
                .stockQuantity(product.getStockQuantity())
                .build();

        return WishlistDto.builder()
                .id(item.getId())
                .product(productDto)
                .createdAt(item.getCreatedAt())
                .build();
    }
}

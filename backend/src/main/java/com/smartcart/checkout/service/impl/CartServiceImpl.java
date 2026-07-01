package com.smartcart.checkout.service.impl;

import com.smartcart.checkout.dto.CartDto;
import com.smartcart.checkout.dto.CartItemDto;
import com.smartcart.checkout.dto.ProductDto;
import com.smartcart.checkout.exception.BadRequestException;
import com.smartcart.checkout.exception.ResourceNotFoundException;
import com.smartcart.checkout.model.Cart;
import com.smartcart.checkout.model.CartItem;
import com.smartcart.checkout.model.Product;
import com.smartcart.checkout.model.User;
import com.smartcart.checkout.repository.CartItemRepository;
import com.smartcart.checkout.repository.CartRepository;
import com.smartcart.checkout.repository.ProductRepository;
import com.smartcart.checkout.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    @Transactional
    public Cart getOrCreateActiveCartForUser(User user) {
        return cartRepository.findByUserIdAndStatus(user.getId(), "active")
                .orElseGet(() -> {
                    Cart cart = Cart.builder()
                            .user(user)
                            .status("active")
                            .totalAmount(BigDecimal.ZERO)
                            .cartLocked(false)
                            .build();
                    return cartRepository.save(cart);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public CartDto getCartDtoForUser(User user) {
        Cart cart = getOrCreateActiveCartForUser(user);
        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());
        return convertToDto(cart, items);
    }

    @Override
    @Transactional
    public CartDto addItemToCart(User user, UUID productId, Integer quantity) {
        Cart cart = getOrCreateActiveCartForUser(user);
        if (Boolean.TRUE.equals(cart.getCartLocked())) {
            throw new BadRequestException("Cannot add items to a locked cart");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));

        if (product.getStockQuantity() < quantity) {
            throw new BadRequestException("Not enough stock available for product: " + product.getName());
        }

        CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElse(null);

        if (cartItem != null) {
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
            cartItemRepository.save(cartItem);
        } else {
            cartItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(quantity)
                    .price(product.getPrice())
                    .build();
            cartItemRepository.save(cartItem);
        }

        updateCartTotal(cart);
        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());
        return convertToDto(cart, items);
    }

    @Override
    @Transactional
    public CartDto updateCartItemQuantity(User user, UUID itemId, Integer quantity) {
        Cart cart = getOrCreateActiveCartForUser(user);
        if (Boolean.TRUE.equals(cart.getCartLocked())) {
            throw new BadRequestException("Cannot update items in a locked cart");
        }

        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with ID: " + itemId));

        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new BadRequestException("Cart item does not belong to your cart");
        }

        if (quantity <= 0) {
            cartItemRepository.delete(cartItem);
        } else {
            if (cartItem.getProduct().getStockQuantity() < quantity) {
                throw new BadRequestException("Not enough stock available for product: " + cartItem.getProduct().getName());
            }
            cartItem.setQuantity(quantity);
            cartItemRepository.save(cartItem);
        }

        updateCartTotal(cart);
        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());
        return convertToDto(cart, items);
    }

    @Override
    @Transactional
    public CartDto removeItemFromCart(User user, UUID itemId) {
        Cart cart = getOrCreateActiveCartForUser(user);
        if (Boolean.TRUE.equals(cart.getCartLocked())) {
            throw new BadRequestException("Cannot remove items from a locked cart");
        }

        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with ID: " + itemId));

        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new BadRequestException("Cart item does not belong to your cart");
        }

        cartItemRepository.delete(cartItem);
        updateCartTotal(cart);
        
        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());
        return convertToDto(cart, items);
    }

    @Override
    @Transactional
    public CartDto clearCart(User user) {
        Cart cart = getOrCreateActiveCartForUser(user);
        if (Boolean.TRUE.equals(cart.getCartLocked())) {
            throw new BadRequestException("Cannot clear a locked cart");
        }

        cartItemRepository.deleteByCartId(cart.getId());
        cart.setTotalAmount(BigDecimal.ZERO);
        cartRepository.save(cart);

        return convertToDto(cart, new ArrayList<>());
    }

    @Override
    @Transactional
    public Cart lockCart(UUID cartId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
        cart.setCartLocked(true);
        return cartRepository.save(cart);
    }

    private void updateCartTotal(Cart cart) {
        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());
        BigDecimal total = items.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        cart.setTotalAmount(total);
        cartRepository.save(cart);
    }

    private CartDto convertToDto(Cart cart, List<CartItem> items) {
        List<CartItemDto> itemDtos = items.stream().map(item -> CartItemDto.builder()
                .id(item.getId())
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .product(ProductDto.builder()
                        .id(item.getProduct().getId())
                        .name(item.getProduct().getName())
                        .description(item.getProduct().getDescription())
                        .price(item.getProduct().getPrice())
                        .barcode(item.getProduct().getBarcode())
                        .weightGrams(item.getProduct().getWeightGrams())
                        .imageUrl(item.getProduct().getImageUrl())
                        .category(item.getProduct().getCategory())
                        .stockQuantity(item.getProduct().getStockQuantity())
                        .build())
                .build()).collect(Collectors.toList());

        return CartDto.builder()
                .id(cart.getId())
                .userId(cart.getUser().getId())
                .status(cart.getStatus())
                .totalAmount(cart.getTotalAmount())
                .cartLocked(cart.getCartLocked())
                .items(itemDtos)
                .build();
    }
}

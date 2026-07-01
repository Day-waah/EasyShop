package com.smartcart.checkout.service.impl;

import com.smartcart.checkout.dto.DashboardStatsDto;
import com.smartcart.checkout.dto.OrderDto;
import com.smartcart.checkout.dto.OrderItemDto;
import com.smartcart.checkout.dto.OrderPlacementRequest;
import com.smartcart.checkout.dto.ProductDto;
import com.smartcart.checkout.exception.BadRequestException;
import com.smartcart.checkout.exception.ResourceNotFoundException;
import com.smartcart.checkout.model.*;
import com.smartcart.checkout.repository.*;
import com.smartcart.checkout.service.CartService;
import com.smartcart.checkout.service.OrderService;
import com.smartcart.checkout.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private com.smartcart.checkout.service.EmailService emailService;

    @Autowired
    private CartService cartService;

    @Override
    @Transactional
    public OrderDto placeOrder(User user, OrderPlacementRequest request) {
        // Retrieve active cart
        Cart cart = cartRepository.findByUserIdAndStatus(user.getId(), "active")
                .orElseThrow(() -> new BadRequestException("No active cart found"));

        List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());
        if (cartItems.isEmpty()) {
            throw new BadRequestException("Active cart is empty");
        }

        // Lock cart
        cartService.lockCart(cart.getId());

        // Calculate expected weight
        int totalWeightGrams = cartItems.stream()
                .mapToInt(item -> (item.getProduct().getWeightGrams() != null ? item.getProduct().getWeightGrams() : 0) * item.getQuantity())
                .sum();

        // Create Order
        Order order = Order.builder()
                .user(user)
                .cart(cart)
                .totalAmount(cart.getTotalAmount())
                .paymentStatus("pending") // Razorpay payment will verify and update this
                .weightVerificationStatus("pending")
                .paymentMethod(request.getPaymentMethod())
                .expectedWeightGrams(totalWeightGrams)
                .weightVerified(false)
                .build();

        Order savedOrder = orderRepository.save(order);
        try {
            emailService.sendOrderConfirmationEmail(user, savedOrder);
        } catch (Exception e) {
            // Ignore email errors
        }

        // Create Order Items and decrease product stock
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new BadRequestException("Insufficient stock for product: " + product.getName());
            }
            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
            productRepository.save(product);

            OrderItem orderItem = OrderItem.builder()
                    .order(savedOrder)
                    .product(product)
                    .quantity(cartItem.getQuantity())
                    .price(cartItem.getPrice())
                    .build();
            orderItems.add(orderItemRepository.save(orderItem));
        }

        // Close cart
        cart.setStatus("completed");
        cartRepository.save(cart);

        return convertToDto(savedOrder, orderItems);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> getOrderHistoryForUser(User user) {
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        return orders.stream()
                .map(order -> {
                    List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
                    return convertToDto(order, items);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDto getOrderById(UUID orderId, User user) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        // Authorization check: User can only see their own order unless they are Admin
        if (!order.getUser().getId().equals(user.getId()) && !user.getRole().name().equals("ADMIN")) {
            throw new BadRequestException("You are not authorized to view this order");
        }

        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        return convertToDto(order, items);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> getAllOrdersForAdmin() {
        List<Order> orders = orderRepository.findAllByOrderByCreatedAtDesc();
        return orders.stream()
                .map(order -> {
                    List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
                    return convertToDto(order, items);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderDto updateOrderStatus(UUID orderId, String paymentStatus, String weightVerificationStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        if (paymentStatus != null) {
            order.setPaymentStatus(paymentStatus);
        }
        if (weightVerificationStatus != null) {
            order.setWeightVerificationStatus(weightVerificationStatus);
            if (weightVerificationStatus.equalsIgnoreCase("verified")) {
                order.setWeightVerified(true);
            }
        }

        Order updatedOrder = orderRepository.save(order);
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        return convertToDto(updatedOrder, items);
    }

    private OrderDto convertToDto(Order order, List<OrderItem> items) {
        List<OrderItemDto> itemDtos = items.stream().map(item -> OrderItemDto.builder()
                .id(item.getId())
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .product(ProductDto.builder()
                        .id(item.getProduct().getId())
                        .name(item.getProduct().getName())
                        .price(item.getProduct().getPrice())
                        .weightGrams(item.getProduct().getWeightGrams())
                        .imageUrl(item.getProduct().getImageUrl())
                        .barcode(item.getProduct().getBarcode())
                        .category(item.getProduct().getCategory())
                        .build())
                .build()).collect(Collectors.toList());

        String status = "pending";
        if (Boolean.TRUE.equals(order.getWeightVerified())) {
            status = "completed";
        } else if ("paid".equals(order.getPaymentStatus())) {
            status = "paid";
        } else if ("failed".equals(order.getPaymentStatus())) {
            status = "failed";
        }

        return OrderDto.builder()
                .id(order.getId())
                .userId(order.getUser().getId())
                .totalAmount(order.getTotalAmount())
                .status(status)
                .paymentStatus(order.getPaymentStatus())
                .weightVerificationStatus(order.getWeightVerificationStatus())
                .paymentMethod(order.getPaymentMethod())
                .paymentId(order.getPaymentId())
                .expectedWeightGrams(order.getExpectedWeightGrams())
                .actualWeightGrams(order.getActualWeightGrams())
                .weightVerified(order.getWeightVerified())
                .createdAt(order.getCreatedAt())
                .items(itemDtos)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardStatsDto getDashboardStats() {
        List<Order> orders = orderRepository.findAll();
        long totalOrders = orders.size();
        BigDecimal totalRevenue = orders.stream()
                .filter(o -> "paid".equals(o.getPaymentStatus()) || "completed".equals(o.getPaymentStatus()))
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal averageOrderValue = BigDecimal.ZERO;
        if (totalOrders > 0) {
            averageOrderValue = totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, java.math.RoundingMode.HALF_UP);
        }

        long pendingOrders = orders.stream()
                .filter(o -> "pending".equals(o.getPaymentStatus()) || !"verified".equals(o.getWeightVerificationStatus()))
                .count();

        long activeUsers = userRepository.count();

        return DashboardStatsDto.builder()
                .totalRevenue(totalRevenue)
                .totalOrders(totalOrders)
                .averageOrderValue(averageOrderValue)
                .pendingOrders(pendingOrders)
                .activeUsers(activeUsers)
                .customerSatisfaction(4.8)
                .build();
    }
}

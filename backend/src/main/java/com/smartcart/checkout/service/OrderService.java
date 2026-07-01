package com.smartcart.checkout.service;

import com.smartcart.checkout.dto.DashboardStatsDto;
import com.smartcart.checkout.dto.OrderDto;
import com.smartcart.checkout.dto.OrderPlacementRequest;
import com.smartcart.checkout.model.User;

import java.util.List;
import java.util.UUID;

public interface OrderService {
    OrderDto placeOrder(User user, OrderPlacementRequest request);
    List<OrderDto> getOrderHistoryForUser(User user);
    OrderDto getOrderById(UUID orderId, User user);
    List<OrderDto> getAllOrdersForAdmin();
    OrderDto updateOrderStatus(UUID orderId, String paymentStatus, String weightVerificationStatus);
    DashboardStatsDto getDashboardStats();
}

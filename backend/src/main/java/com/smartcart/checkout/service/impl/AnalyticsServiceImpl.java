package com.smartcart.checkout.service.impl;

import com.smartcart.checkout.dto.AnalyticsSummaryDto;
import com.smartcart.checkout.dto.DailySalesDto;
import com.smartcart.checkout.dto.MonthlyRevenueDto;
import com.smartcart.checkout.dto.TopProductDto;
import com.smartcart.checkout.model.Order;
import com.smartcart.checkout.model.OrderItem;
import com.smartcart.checkout.repository.OrderItemRepository;
import com.smartcart.checkout.repository.OrderRepository;
import com.smartcart.checkout.repository.ProductRepository;
import com.smartcart.checkout.repository.UserRepository;
import com.smartcart.checkout.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;

    @Override
    public AnalyticsSummaryDto getAnalyticsSummary() {
        Long totalUsers = userRepository.count();
        Long totalOrders = orderRepository.count();
        
        List<Order> paidOrders = orderRepository.findAll().stream()
                .filter(o -> "paid".equalsIgnoreCase(o.getPaymentStatus()))
                .collect(Collectors.toList());

        BigDecimal totalRevenue = paidOrders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Long productsSold = orderItemRepository.findAll().stream()
                .filter(item -> "paid".equalsIgnoreCase(item.getOrder().getPaymentStatus()))
                .mapToLong(OrderItem::getQuantity)
                .sum();

        Long lowStockCount = productRepository.findAll().stream()
                .filter(p -> p.getStockQuantity() <= 5)
                .count();

        Long pendingOrders = orderRepository.findAll().stream()
                .filter(o -> "pending".equalsIgnoreCase(o.getPaymentStatus()))
                .count();

        return AnalyticsSummaryDto.builder()
                .totalUsers(totalUsers)
                .totalOrders(totalOrders)
                .totalRevenue(totalRevenue)
                .productsSold(productsSold)
                .lowStockCount(lowStockCount)
                .pendingOrders(pendingOrders)
                .build();
    }

    @Override
    public List<MonthlyRevenueDto> getMonthlyRevenue() {
        List<Order> paidOrders = orderRepository.findAll().stream()
                .filter(o -> "paid".equalsIgnoreCase(o.getPaymentStatus()))
                .collect(Collectors.toList());

        Map<String, BigDecimal> monthlyMap = new LinkedHashMap<>();
        
        for (Order order : paidOrders) {
            String month = order.getCreatedAt().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) 
                    + " " + order.getCreatedAt().getYear();
            monthlyMap.put(month, monthlyMap.getOrDefault(month, BigDecimal.ZERO).add(order.getTotalAmount()));
        }

        List<MonthlyRevenueDto> list = new ArrayList<>();
        monthlyMap.forEach((month, revenue) -> list.add(new MonthlyRevenueDto(month, revenue)));
        return list;
    }

    @Override
    public List<DailySalesDto> getDailySales() {
        List<Order> paidOrders = orderRepository.findAll().stream()
                .filter(o -> "paid".equalsIgnoreCase(o.getPaymentStatus()))
                .collect(Collectors.toList());

        Map<LocalDate, List<Order>> dailyMap = paidOrders.stream()
                .collect(Collectors.groupingBy(o -> o.getCreatedAt().toLocalDate()));

        List<DailySalesDto> list = dailyMap.entrySet().stream()
                .map(entry -> {
                    BigDecimal totalSales = entry.getValue().stream()
                            .map(Order::getTotalAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return DailySalesDto.builder()
                            .date(entry.getKey())
                            .sales(totalSales)
                            .orderCount(entry.getValue().size())
                            .build();
                })
                .sorted(Comparator.comparing(DailySalesDto::getDate))
                .collect(Collectors.toList());

        return list;
    }

    @Override
    public List<TopProductDto> getTopProducts() {
        List<OrderItem> items = orderItemRepository.findAll().stream()
                .filter(item -> "paid".equalsIgnoreCase(item.getOrder().getPaymentStatus()))
                .collect(Collectors.toList());

        Map<String, Long> productQuantityMap = items.stream()
                .collect(Collectors.groupingBy(
                        item -> item.getProduct().getName(),
                        Collectors.summingLong(OrderItem::getQuantity)
                ));

        return productQuantityMap.entrySet().stream()
                .map(entry -> new TopProductDto(entry.getKey(), entry.getValue()))
                .sorted((a, b) -> b.getQuantitySold().compareTo(a.getQuantitySold()))
                .limit(5)
                .collect(Collectors.toList());
    }
}

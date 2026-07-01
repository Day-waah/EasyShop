package com.smartcart.checkout.controller;

import com.smartcart.checkout.dto.AnalyticsSummaryDto;
import com.smartcart.checkout.dto.DailySalesDto;
import com.smartcart.checkout.dto.MonthlyRevenueDto;
import com.smartcart.checkout.dto.TopProductDto;
import com.smartcart.checkout.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/summary")
    public ResponseEntity<AnalyticsSummaryDto> getSummary() {
        return ResponseEntity.ok(analyticsService.getAnalyticsSummary());
    }

    @GetMapping("/revenue")
    public ResponseEntity<List<MonthlyRevenueDto>> getMonthlyRevenue() {
        return ResponseEntity.ok(analyticsService.getMonthlyRevenue());
    }

    @GetMapping("/sales")
    public ResponseEntity<List<DailySalesDto>> getDailySales() {
        return ResponseEntity.ok(analyticsService.getDailySales());
    }

    @GetMapping("/top-products")
    public ResponseEntity<List<TopProductDto>> getTopProducts() {
        return ResponseEntity.ok(analyticsService.getTopProducts());
    }
}

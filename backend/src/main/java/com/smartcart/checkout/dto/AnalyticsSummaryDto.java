package com.smartcart.checkout.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AnalyticsSummaryDto {
    private Long totalUsers;
    private Long totalOrders;
    private BigDecimal totalRevenue;
    private Long productsSold;
    private Long lowStockCount;
    private Long pendingOrders;
}

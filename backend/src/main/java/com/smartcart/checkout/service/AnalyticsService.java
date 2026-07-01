package com.smartcart.checkout.service;

import com.smartcart.checkout.dto.AnalyticsSummaryDto;
import com.smartcart.checkout.dto.DailySalesDto;
import com.smartcart.checkout.dto.MonthlyRevenueDto;
import com.smartcart.checkout.dto.TopProductDto;

import java.util.List;

public interface AnalyticsService {
    AnalyticsSummaryDto getAnalyticsSummary();
    List<MonthlyRevenueDto> getMonthlyRevenue();
    List<DailySalesDto> getDailySales();
    List<TopProductDto> getTopProducts();
}

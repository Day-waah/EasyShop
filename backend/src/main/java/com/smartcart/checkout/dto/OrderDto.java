package com.smartcart.checkout.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDto {
    private UUID id;
    private UUID userId;
    private BigDecimal totalAmount;
    private String status;
    private String paymentStatus;
    private String weightVerificationStatus;
    private String paymentMethod;
    private String paymentId;
    private Integer expectedWeightGrams;
    private Integer actualWeightGrams;
    private Boolean weightVerified;
    private LocalDateTime createdAt;
    private List<OrderItemDto> items;
}

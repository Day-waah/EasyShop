package com.smartcart.checkout.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartDto {
    private UUID id;
    private UUID userId;
    private String status;
    private BigDecimal totalAmount;
    private Boolean cartLocked;
    private List<CartItemDto> items;
}

package com.smartcart.checkout.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class WeightVerificationRequest {
    @NotNull(message = "Order ID is required")
    private UUID orderId;

    @NotNull(message = "Actual weight is required")
    private Integer actualWeight;
}

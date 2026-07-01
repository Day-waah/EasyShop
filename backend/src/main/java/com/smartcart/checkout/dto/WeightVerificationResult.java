package com.smartcart.checkout.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeightVerificationResult {
    private UUID orderId;
    private Integer expectedWeight;
    private Integer actualWeight;
    private Integer weightDifference;
    private Integer tolerance;
    private Boolean weightMatch;
    private Double confidence;
    private String status;
    private String message;
}

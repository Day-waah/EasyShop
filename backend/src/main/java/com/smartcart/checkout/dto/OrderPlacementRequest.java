package com.smartcart.checkout.dto;

import lombok.Data;

@Data
public class OrderPlacementRequest {
    private String paymentMethod;
    private String paymentId;
}

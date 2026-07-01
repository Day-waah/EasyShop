package com.smartcart.checkout.dto;

import lombok.Data;

@Data
public class OrderStatusUpdateRequest {
    private String status;
    private String weightVerificationStatus;
}

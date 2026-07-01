package com.smartcart.checkout.service;

import com.smartcart.checkout.dto.PaymentOrderResponse;
import com.smartcart.checkout.dto.PaymentVerificationRequest;

import java.util.UUID;

public interface PaymentService {
    PaymentOrderResponse createRazorpayOrder(UUID orderId) throws Exception;
    boolean verifyPaymentSignature(PaymentVerificationRequest request);
}

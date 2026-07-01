package com.smartcart.checkout.controller;

import com.smartcart.checkout.dto.PaymentOrderResponse;
import com.smartcart.checkout.dto.PaymentVerificationRequest;
import com.smartcart.checkout.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create-order")
    public ResponseEntity<PaymentOrderResponse> createOrder(@RequestParam("orderId") UUID orderId) {
        try {
            PaymentOrderResponse response = paymentService.createRazorpayOrder(orderId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new RuntimeException("Failed to initiate payment: " + e.getMessage());
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(@Valid @RequestBody PaymentVerificationRequest request) {
        boolean verified = paymentService.verifyPaymentSignature(request);
        Map<String, Object> response = new HashMap<>();
        response.put("verified", verified);
        if (verified) {
            response.put("message", "Payment verified successfully!");
            return ResponseEntity.ok(response);
        } else {
            response.put("message", "Payment signature verification failed.");
            return ResponseEntity.badRequest().body(response);
        }
    }
}

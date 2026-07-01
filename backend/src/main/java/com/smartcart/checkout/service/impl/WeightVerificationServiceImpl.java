package com.smartcart.checkout.service.impl;

import com.smartcart.checkout.dto.WeightVerificationRequest;
import com.smartcart.checkout.dto.WeightVerificationResult;
import com.smartcart.checkout.exception.ResourceNotFoundException;
import com.smartcart.checkout.model.Order;
import com.smartcart.checkout.repository.OrderRepository;
import com.smartcart.checkout.service.WeightVerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class WeightVerificationServiceImpl implements WeightVerificationService {

    @Autowired
    private OrderRepository orderRepository;

    @Override
    @Transactional
    public WeightVerificationResult validateWeight(WeightVerificationRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + request.getOrderId()));

        int expectedWeight = order.getExpectedWeightGrams() != null ? order.getExpectedWeightGrams() : 0;
        int actualWeight = request.getActualWeight();

        // Calculate weight tolerance (±5% or minimum 50g)
        int tolerance = Math.max((int) (expectedWeight * 0.05), 50);
        int weightDifference = Math.abs(actualWeight - expectedWeight);
        boolean weightMatch = weightDifference <= tolerance;

        String verificationStatus = weightMatch ? "verified" : "failed";
        double confidence = weightMatch ? 0.95 : 0.3;
        String message = weightMatch 
                ? "Weight verification successful" 
                : "Weight mismatch detected. Expected: " + expectedWeight + "g, Actual: " + actualWeight + "g";

        // Update order verification results
        order.setActualWeightGrams(actualWeight);
        order.setWeightVerified(weightMatch);
        order.setWeightVerificationStatus(verificationStatus);
        
        orderRepository.save(order);

        return WeightVerificationResult.builder()
                .orderId(order.getId())
                .expectedWeight(expectedWeight)
                .actualWeight(actualWeight)
                .weightDifference(weightDifference)
                .tolerance(tolerance)
                .weightMatch(weightMatch)
                .confidence(confidence)
                .status(verificationStatus)
                .message(message)
                .build();
    }
}

package com.smartcart.checkout.service;

import com.smartcart.checkout.dto.WeightVerificationResult;
import com.smartcart.checkout.dto.WeightVerificationRequest;

public interface WeightVerificationService {
    WeightVerificationResult validateWeight(WeightVerificationRequest request);
}

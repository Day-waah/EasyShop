package com.smartcart.checkout.controller;

import com.smartcart.checkout.dto.WeightVerificationRequest;
import com.smartcart.checkout.dto.WeightVerificationResult;
import com.smartcart.checkout.service.WeightVerificationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/verification")
public class VerificationController {

    @Autowired
    private WeightVerificationService weightVerificationService;

    @PostMapping("/start")
    public ResponseEntity<Map<String, String>> startVerification() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Scale initialized. Place items on checkout scale.");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/validate")
    public ResponseEntity<WeightVerificationResult> validateWeight(
            @Valid @RequestBody WeightVerificationRequest request) {
        WeightVerificationResult result = weightVerificationService.validateWeight(request);
        return ResponseEntity.ok(result);
    }
}

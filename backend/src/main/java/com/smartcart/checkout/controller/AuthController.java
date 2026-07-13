package com.smartcart.checkout.controller;

import com.smartcart.checkout.dto.*;
import com.smartcart.checkout.model.User;
import com.smartcart.checkout.service.UserService;
import com.smartcart.checkout.service.OtpService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private OtpService otpService;

    @Autowired
    private com.smartcart.checkout.service.RefreshTokenService refreshTokenService;

    @Autowired
    private com.smartcart.checkout.security.JwtUtils jwtUtils;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {
        User user = userService.registerUser(registerRequest);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "User registered successfully!");
        response.put("userId", user.getId());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        JwtResponse jwtResponse = userService.authenticateUser(loginRequest);
        return ResponseEntity.ok(jwtResponse);
    }

    @PostMapping("/google")
    public ResponseEntity<JwtResponse> authenticateGoogleUser(@Valid @RequestBody GoogleLoginRequest googleLoginRequest) {
        JwtResponse jwtResponse = userService.authenticateGoogleUser(googleLoginRequest.getIdToken());
        return ResponseEntity.ok(jwtResponse);
    }

    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@Valid @RequestBody OtpRequest otpRequest) {
        otpService.generateAndSendOtp(otpRequest.getPhone());
        Map<String, String> response = new HashMap<>();
        response.put("message", "OTP sent successfully to " + otpRequest.getPhone());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<JwtResponse> verifyOtp(@Valid @RequestBody OtpVerifyRequest otpVerifyRequest) {
        boolean isValid = otpService.verifyOtp(otpVerifyRequest.getPhone(), otpVerifyRequest.getOtpCode());
        if (isValid) {
            JwtResponse jwtResponse = userService.authenticatePhoneUser(otpVerifyRequest.getPhone(), otpVerifyRequest.getName());
            return ResponseEntity.ok(jwtResponse);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/refreshtoken")
    public ResponseEntity<?> refreshToken(@Valid @RequestBody com.smartcart.checkout.dto.TokenRefreshRequest request) {
        String requestRefreshToken = request.getRefreshToken();
        
        return refreshTokenService.findByToken(requestRefreshToken)
                .map(refreshTokenService::verifyExpiration)
                .map(com.smartcart.checkout.model.RefreshToken::getUser)
                .map(user -> {
                    String token = jwtUtils.generateTokenFromUsername(user.getEmail());
                    return ResponseEntity.ok(com.smartcart.checkout.dto.TokenRefreshResponse.builder()
                            .accessToken(token)
                            .refreshToken(requestRefreshToken)
                            .build());
                })
                .orElseThrow(() -> new com.smartcart.checkout.exception.BadRequestException("Refresh token is not in database!"));
    }
}

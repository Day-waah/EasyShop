package com.smartcart.checkout.service;

import com.smartcart.checkout.model.OtpVerification;

public interface OtpService {
    OtpVerification generateAndSendOtp(String phone);
    boolean verifyOtp(String phone, String otpCode);
}

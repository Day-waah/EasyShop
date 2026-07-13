package com.smartcart.checkout.service;

import com.smartcart.checkout.dto.JwtResponse;
import com.smartcart.checkout.dto.LoginRequest;
import com.smartcart.checkout.dto.RegisterRequest;
import com.smartcart.checkout.model.User;

import java.util.UUID;

public interface UserService {
    User registerUser(RegisterRequest request);
    JwtResponse authenticateUser(LoginRequest request);
    User getUserById(UUID id);
    User getCurrentUser();
    JwtResponse authenticateGoogleUser(String idToken);
    JwtResponse authenticatePhoneUser(String phone, String name);
}

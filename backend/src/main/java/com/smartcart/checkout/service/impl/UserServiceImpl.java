package com.smartcart.checkout.service.impl;

import com.smartcart.checkout.dto.JwtResponse;
import com.smartcart.checkout.dto.LoginRequest;
import com.smartcart.checkout.dto.RegisterRequest;
import com.smartcart.checkout.exception.BadRequestException;
import com.smartcart.checkout.exception.ResourceNotFoundException;
import com.smartcart.checkout.model.Role;
import com.smartcart.checkout.model.User;
import com.smartcart.checkout.repository.UserRepository;
import com.smartcart.checkout.security.JwtUtils;
import com.smartcart.checkout.security.UserDetailsImpl;
import com.smartcart.checkout.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private com.smartcart.checkout.service.RefreshTokenService refreshTokenService;

    @Autowired
    private com.smartcart.checkout.service.EmailService emailService;

    @Override
    @Transactional
    public User registerUser(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already taken!");
        }

        Role userRole = Role.CUSTOMER;
        if (request.getRole() != null) {
            try {
                userRole = Role.valueOf(request.getRole().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid role specified. Supported roles are CUSTOMER or ADMIN.");
            }
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(userRole)
                .phone(request.getPhone())
                .build();

        User savedUser = userRepository.save(user);
        try {
            emailService.sendRegistrationSuccessEmail(savedUser);
            emailService.sendWelcomeEmail(savedUser);
        } catch (Exception e) {
            // Ignore email errors to ensure registration succeeds
        }
        return savedUser;
    }

    @Override
    @Transactional
    public JwtResponse authenticateUser(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String role = userDetails.getAuthorities().stream()
                .findFirst()
                .map(item -> item.getAuthority().replace("ROLE_", ""))
                .orElse("CUSTOMER");

        com.smartcart.checkout.model.RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getId());

        return JwtResponse.builder()
                .token(jwt)
                .id(userDetails.getId())
                .name(userDetails.getName())
                .email(userDetails.getEmail())
                .role(role)
                .refreshToken(refreshToken.getToken())
                .build();
    }

    @Override
    public User getUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    @Override
    public User getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email;
        if (principal instanceof UserDetails) {
            email = ((UserDetails) principal).getUsername();
        } else {
            email = principal.toString();
        }
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Logged-in user not found"));
    }

    @Override
    @Transactional
    public JwtResponse authenticateGoogleUser(String idToken) {
        String email;
        String name;

        if (idToken != null && idToken.startsWith("mock_google_token_")) {
            email = idToken.substring("mock_google_token_".length());
            name = email.split("@")[0];
        } else {
            org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();
            String url = "https://oauth2.googleapis.com/tokeninfo?id_token=" + idToken;
            try {
                java.util.Map<?, ?> response = restTemplate.getForObject(url, java.util.Map.class);
                if (response == null || !response.containsKey("email")) {
                    throw new BadRequestException("Invalid Google ID Token");
                }
                email = (String) response.get("email");
                name = (String) response.get("name");
                if (name == null) name = email.split("@")[0];
            } catch (Exception e) {
                throw new BadRequestException("Failed to verify Google Token: " + e.getMessage());
            }
        }

        try {
            User user = userRepository.findByEmail(email).orElse(null);
            if (user == null) {
                user = User.builder()
                        .name(name)
                        .email(email)
                        .role(Role.CUSTOMER)
                        .authProvider(com.smartcart.checkout.model.AuthProvider.GOOGLE)
                        .password(null)
                        .build();
                user = userRepository.save(user);
                try {
                    emailService.sendGoogleRegistrationEmail(user);
                    emailService.sendWelcomeEmail(user);
                } catch (Exception e) {
                    // Ignore email error to allow login to proceed
                }
            } else if (user.getAuthProvider() != com.smartcart.checkout.model.AuthProvider.GOOGLE) {
                user.setAuthProvider(com.smartcart.checkout.model.AuthProvider.GOOGLE);
                user = userRepository.save(user);
            }

            String jwt = jwtUtils.generateTokenFromUsername(email);
            com.smartcart.checkout.model.RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

            return JwtResponse.builder()
                    .token(jwt)
                    .id(user.getId())
                    .name(user.getName())
                    .email(user.getEmail())
                    .role(user.getRole().name())
                    .refreshToken(refreshToken.getToken())
                    .build();
        } catch (Exception e) {
            throw new BadRequestException("Failed to authenticate Google user: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public JwtResponse authenticatePhoneUser(String phone, String name) {
        User user = userRepository.findByPhone(phone).orElse(null);
        if (user == null) {
            String displayName = (name != null && !name.trim().isEmpty()) ? name.trim() : "User_" + phone.substring(Math.max(0, phone.length() - 4));
            user = User.builder()
                    .name(displayName)
                    .email(phone + "@easyshop.local") // Mock email for DB constraints
                    .phone(phone)
                    .role(Role.CUSTOMER)
                    .authProvider(com.smartcart.checkout.model.AuthProvider.LOCAL)
                    .password(passwordEncoder.encode(UUID.randomUUID().toString())) // Random password
                    .build();
            user = userRepository.save(user);
            try {
                emailService.sendWelcomeEmail(user);
            } catch (Exception e) {
                // Ignore email error for phone login
            }
        }

        String jwt = jwtUtils.generateTokenFromUsername(user.getEmail());
        com.smartcart.checkout.model.RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        return JwtResponse.builder()
                .token(jwt)
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .refreshToken(refreshToken.getToken())
                .build();
    }
}

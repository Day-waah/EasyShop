package com.smartcart.checkout.service;

import com.smartcart.checkout.model.Order;
import com.smartcart.checkout.model.User;

public interface EmailService {
    void sendRegistrationSuccessEmail(User user);
    void sendWelcomeEmail(User user);
    void sendGoogleRegistrationEmail(User user);
    void sendOrderConfirmationEmail(User user, Order order);
    void sendPaymentSuccessAndInvoiceEmail(User user, Order order);
    void sendPasswordResetEmail(User user, String resetLink);
    void sendAccountVerificationEmail(User user, String verificationLink);
}

package com.smartcart.checkout.service.impl;

import com.smartcart.checkout.model.Order;
import com.smartcart.checkout.model.User;
import com.smartcart.checkout.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Async
    private void sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            helper.setFrom("noreply@smartcart.com");
            mailSender.send(message);
            log.info("Email sent successfully to {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    @Override
    public void sendRegistrationSuccessEmail(User user) {
        String html = "<h2>Registration Successful</h2>" +
                "<p>Dear " + user.getName() + ",</p>" +
                "<p>Thank you for registering an account on SmartCart. We are thrilled to welcome you to our digital retail ecosystem.</p>" +
                "<p>Best Regards,<br>The SmartCart Team</p>";
        sendHtmlEmail(user.getEmail(), "SmartCart - Registration Successful", html);
    }

    @Override
    public void sendWelcomeEmail(User user) {
        String html = "<h2>Welcome to SmartCart!</h2>" +
                "<p>Hi " + user.getName() + ",</p>" +
                "<p>You are now ready to shop! Use our interactive dashboard, checkout cart items, scan barcodes, and complete payment securely.</p>" +
                "<br><p>Best Regards,<br>The SmartCart Team</p>";
        sendHtmlEmail(user.getEmail(), "Welcome to SmartCart", html);
    }

    @Override
    public void sendGoogleRegistrationEmail(User user) {
        String html = "<h2>Welcome to SmartCart via Google!</h2>" +
                "<p>Hi " + user.getName() + ",</p>" +
                "<p>Your profile was successfully created and linked via Google Sign-In.</p>" +
                "<p>Best Regards,<br>The SmartCart Team</p>";
        sendHtmlEmail(user.getEmail(), "SmartCart - Registration via Google Success", html);
    }

    @Override
    public void sendOrderConfirmationEmail(User user, Order order) {
        String html = "<h2>Order Confirmed!</h2>" +
                "<p>Hi " + user.getName() + ",</p>" +
                "<p>Your order has been registered and is pending verification. Details:</p>" +
                "<ul>" +
                "  <li>Order ID: " + order.getId() + "</li>" +
                "  <li>Total Amount: INR " + order.getTotalAmount() + "</li>" +
                "</ul>" +
                "<p>Thank you for shopping with us!</p>";
        sendHtmlEmail(user.getEmail(), "SmartCart - Order Confirmation for ID: " + order.getId(), html);
    }

    @Override
    public void sendPaymentSuccessAndInvoiceEmail(User user, Order order) {
        String html = "<h2>Payment Received & Invoice Deliverable</h2>" +
                "<p>Hi " + user.getName() + ",</p>" +
                "<p>We have successfully verified your payment signature. Here is your invoice info:</p>" +
                "<table border='1' cellpadding='5' style='border-collapse: collapse;'>" +
                "  <tr><th>Order ID</th><td>" + order.getId() + "</td></tr>" +
                "  <tr><th>Amount Paid</th><td>INR " + order.getTotalAmount() + "</td></tr>" +
                "  <tr><th>Status</th><td>PAID</td></tr>" +
                "</table>" +
                "<p>Best Regards,<br>The SmartCart Team</p>";
        sendHtmlEmail(user.getEmail(), "SmartCart - Payment Invoice: " + order.getId(), html);
    }

    @Override
    public void sendPasswordResetEmail(User user, String resetLink) {
        String html = "<h2>Password Reset Request</h2>" +
                "<p>Hi " + user.getName() + ",</p>" +
                "<p>Click the link below to reset your password:</p>" +
                "<p><a href='" + resetLink + "'>Reset Password Link</a></p>" +
                "<p>If you did not make this request, you can safely ignore this email.</p>";
        sendHtmlEmail(user.getEmail(), "SmartCart - Password Reset Link", html);
    }

    @Override
    public void sendAccountVerificationEmail(User user, String verificationLink) {
        String html = "<h2>Verify Your Account</h2>" +
                "<p>Hi " + user.getName() + ",</p>" +
                "<p>Click the link below to verify your email address:</p>" +
                "<p><a href='" + verificationLink + "'>Verify Email Address</a></p>";
        sendHtmlEmail(user.getEmail(), "SmartCart - Verify Your Account", html);
    }
}

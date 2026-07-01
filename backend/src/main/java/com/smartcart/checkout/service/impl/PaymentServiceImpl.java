package com.smartcart.checkout.service.impl;

import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import com.smartcart.checkout.dto.PaymentOrderResponse;
import com.smartcart.checkout.dto.PaymentVerificationRequest;
import com.smartcart.checkout.exception.BadRequestException;
import com.smartcart.checkout.exception.ResourceNotFoundException;
import com.smartcart.checkout.model.Order;
import com.smartcart.checkout.model.Payment;
import com.smartcart.checkout.repository.OrderRepository;
import com.smartcart.checkout.repository.PaymentRepository;
import com.smartcart.checkout.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    @Value("${razorpay.key.id:mock_key}")
    private String keyId;

    @Value("${razorpay.key.secret:mock_secret}")
    private String keySecret;

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final com.smartcart.checkout.service.EmailService emailService;

    @Override
    @Transactional
    public PaymentOrderResponse createRazorpayOrder(UUID orderId) throws Exception {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        RazorpayClient razorpay = new RazorpayClient(keyId, keySecret);

        JSONObject orderRequest = new JSONObject();
        // Convert to paise (INR to Paise: multiply by 100)
        int amountInPaise = order.getTotalAmount().multiply(new BigDecimal(100)).intValue();
        orderRequest.put("amount", amountInPaise);
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", orderId.toString());

        com.razorpay.Order razorpayOrder = razorpay.orders.create(orderRequest);

        String razorpayOrderId = razorpayOrder.get("id");

        // Save payment details as pending
        Payment payment = Payment.builder()
                .order(order)
                .paymentGateway("RAZORPAY")
                .razorpayOrderId(razorpayOrderId)
                .paymentStatus("PENDING")
                .amount(order.getTotalAmount())
                .build();

        paymentRepository.save(payment);

        order.setPaymentId(razorpayOrderId);
        orderRepository.save(order);

        return PaymentOrderResponse.builder()
                .id(razorpayOrderId)
                .entity(razorpayOrder.get("entity"))
                .amount(razorpayOrder.get("amount"))
                .amountPaid(razorpayOrder.get("amount_paid"))
                .amountDue(razorpayOrder.get("amount_due"))
                .currency(razorpayOrder.get("currency"))
                .receipt(razorpayOrder.get("receipt"))
                .status(razorpayOrder.get("status"))
                .createdAt(Long.valueOf(razorpayOrder.get("created_at").toString()))
                .easyShopOrderId(orderId.toString())
                .build();
    }

    @Override
    @Transactional
    public boolean verifyPaymentSignature(PaymentVerificationRequest request) {
        try {
            JSONObject options = new JSONObject();
            options.put("razorpay_payment_id", request.getRazorpayPaymentId());
            options.put("razorpay_order_id", request.getRazorpayOrderId());
            options.put("razorpay_signature", request.getRazorpaySignature());

            // If we are using mock keys, bypass actual signature validation for ease of local testing/demonstration
            boolean isVerified = false;
            if (keyId.equals("your_razorpay_key_id") || keyId.equals("mock_key")) {
                isVerified = true; // Fallback for local testing
            } else {
                isVerified = Utils.verifyPaymentSignature(options, keySecret);
            }

            Order order = orderRepository.findById(UUID.fromString(request.getEasyShopOrderId()))
                    .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

            Payment payment = paymentRepository.findByRazorpayOrderId(request.getRazorpayOrderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Payment record not found"));

            if (isVerified) {
                payment.setTransactionId(request.getRazorpayPaymentId());
                payment.setPaymentStatus("PAID");
                paymentRepository.save(payment);

                order.setPaymentStatus("PAID");
                orderRepository.save(order);

                try {
                    emailService.sendPaymentSuccessAndInvoiceEmail(order.getUser(), order);
                } catch (Exception e) {
                    // Ignore email error
                }
                return true;
            } else {
                payment.setPaymentStatus("FAILED");
                paymentRepository.save(payment);

                order.setPaymentStatus("FAILED");
                orderRepository.save(order);
                return false;
            }
        } catch (Exception e) {
            throw new BadRequestException("Verification failed: " + e.getMessage());
        }
    }
}

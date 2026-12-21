package com.example.service.payment;

import com.example.dto.PaymentRequest;
import com.example.dto.PaymentResponse;

public interface PaymentAdapter {
    PaymentResponse processPayment(PaymentRequest request);
    String getPaymentMethodName();
    boolean supports(String paymentMethod);
}

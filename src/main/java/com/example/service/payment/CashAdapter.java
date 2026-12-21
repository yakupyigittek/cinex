package com.example.service.payment;

import com.example.dto.PaymentRequest;
import com.example.dto.PaymentResponse;

public class CashAdapter implements PaymentAdapter {
    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        // Simulated cash payment processing
        PaymentResponse response = new PaymentResponse();
        
        // For cash payments, typically done at the cinema
        response.setSuccess(true);
        response.setMessage("Nakit ödeme sinemada yapılacaktır");
        response.setTransactionId("CASH-" + System.currentTimeMillis());
        response.setBookingId(request.getBookingId());
        response.setAmount(request.getAmount());
        
        return response;
    }

    @Override
    public String getPaymentMethodName() {
        return "Nakit";
    }

    @Override
    public boolean supports(String paymentMethod) {
        return "CASH".equalsIgnoreCase(paymentMethod);
    }
}

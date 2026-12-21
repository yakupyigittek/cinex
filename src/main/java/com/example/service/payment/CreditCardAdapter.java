package com.example.service.payment;

import com.example.dto.PaymentRequest;
import com.example.dto.PaymentResponse;

public class CreditCardAdapter implements PaymentAdapter {
    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        // Simulated credit card payment processing
        PaymentResponse response = new PaymentResponse();
        
        // Validation
        if (request.getCardNumber() == null || request.getCardNumber().length() < 16) {
            response.setSuccess(false);
            response.setMessage("Geçersiz kart numarası");
            return response;
        }

        if (request.getCvv() == null || request.getCvv().length() != 3) {
            response.setSuccess(false);
            response.setMessage("Geçersiz CVV");
            return response;
        }

        // Simulate payment processing
        response.setSuccess(true);
        response.setMessage("Kredi kartı ile ödeme başarıyla tamamlandı");
        response.setTransactionId("CC-" + System.currentTimeMillis());
        response.setBookingId(request.getBookingId());
        response.setAmount(request.getAmount());
        
        return response;
    }

    @Override
    public String getPaymentMethodName() {
        return "Kredi Kartı";
    }

    @Override
    public boolean supports(String paymentMethod) {
        return "CREDIT_CARD".equalsIgnoreCase(paymentMethod);
    }
}

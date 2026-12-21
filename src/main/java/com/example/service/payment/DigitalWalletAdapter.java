package com.example.service.payment;

import com.example.dto.PaymentRequest;
import com.example.dto.PaymentResponse;

public class DigitalWalletAdapter implements PaymentAdapter {
    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        PaymentResponse response = new PaymentResponse();

        if (request.getAmount() <= 0) {
            response.setSuccess(false);
            response.setMessage("Geçersiz tutar");
            return response;
        }

        String email = request.getWalletEmail();
        if (email == null || !email.contains("@")) {
            response.setSuccess(false);
            response.setMessage("Geçersiz e-mail adresi");
            return response;
        }

        if (request.getWalletPassword() == null || request.getWalletPassword().isBlank()) {
            response.setSuccess(false);
            response.setMessage("Geçersiz şifre");
            return response;
        }

        if (request.getAmount() > 5000) {
            response.setSuccess(false);
            response.setMessage("Yetersiz cüzdan bakiyesi");
            return response;
        }

        response.setSuccess(true);
        response.setMessage("Dijital cüzdan ödeme başarıyla tamamlandı");
        response.setTransactionId("DW-" + System.currentTimeMillis());
        response.setBookingId(request.getBookingId());
        response.setAmount(request.getAmount());
        return response;
    }

    @Override
    public String getPaymentMethodName() {
        return "Dijital Cüzdan";
    }

    @Override
    public boolean supports(String paymentMethod) {
        return "DIGITAL_WALLET".equalsIgnoreCase(paymentMethod);
    }
}

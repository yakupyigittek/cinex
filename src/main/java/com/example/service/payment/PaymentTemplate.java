package com.example.service.payment;

import com.example.dto.PaymentRequest;
import com.example.dto.PaymentResponse;

public abstract class PaymentTemplate {
    
    // Template method - defines the algorithm skeleton
    public final PaymentResponse processPayment(PaymentRequest request) {
        // Step 1: Validate payment request
        if (!validateRequest(request)) {
            PaymentResponse response = new PaymentResponse();
            response.setSuccess(false);
            response.setMessage("Ödeme isteği geçersiz");
            return response;
        }

        // Step 2: Authorize payment (hook method)
        if (!authorizePayment(request)) {
            PaymentResponse response = new PaymentResponse();
            response.setSuccess(false);
            response.setMessage("Ödeme yetkilendirmesi başarısız");
            return response;
        }

        // Step 3: Process payment (abstract method - must be implemented)
        PaymentResponse response = doProcessPayment(request);

        // Step 4: Log transaction (hook method)
        logTransaction(request, response);

        return response;
    }

    // Abstract method - must be implemented by subclasses
    protected abstract PaymentResponse doProcessPayment(PaymentRequest request);

    // Hook methods - can be overridden by subclasses
    protected boolean validateRequest(PaymentRequest request) {
        return request != null && request.getAmount() > 0;
    }

    protected boolean authorizePayment(PaymentRequest request) {
        // Default implementation - authorize all
        return true;
    }

    protected void logTransaction(PaymentRequest request, PaymentResponse response) {
        System.out.println("Transaction logged: " + response.getTransactionId() + 
                         " - Amount: " + response.getAmount() + 
                         " - Status: " + (response.isSuccess() ? "SUCCESS" : "FAILED"));
    }
}

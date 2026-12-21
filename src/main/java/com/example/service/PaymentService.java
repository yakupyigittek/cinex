package com.example.service;

import com.example.service.payment.*;
import com.example.dto.PaymentRequest;
import com.example.dto.PaymentResponse;
import com.example.model.entity.Payment;
import com.example.model.entity.Booking;
import com.example.repository.PaymentRepository;
import com.example.repository.BookingJpaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PaymentService {
    private final List<PaymentAdapter> paymentAdapters;
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private BookingJpaRepository bookingJpaRepository;

    public PaymentService() {
        this.paymentAdapters = new ArrayList<>();
        this.paymentAdapters.add(new CreditCardAdapter());
        this.paymentAdapters.add(new CashAdapter());
        this.paymentAdapters.add(new DigitalWalletAdapter());
    }

    public PaymentResponse processPayment(PaymentRequest request) {
        System.out.println("=== PAYMENT SERVICE PROCESS START ===");
        System.out.println("Payment Method: " + request.getPaymentMethod());
        System.out.println("BookingId in request: " + request.getBookingId());
        
        PaymentAdapter adapter = findAdapter(request.getPaymentMethod());
        if (adapter == null) {
            PaymentResponse response = new PaymentResponse();
            response.setSuccess(false);
            response.setMessage("Desteklenmeyen ödeme yöntemi: " + request.getPaymentMethod());
            return response;
        }

        PaymentResponse response = adapter.processPayment(request);
        System.out.println("Adapter returned success: " + response.isSuccess());
        System.out.println("Transaction ID: " + response.getTransactionId());
        
        // Sadece başarılı ödemeleri kaydet
        if (response.isSuccess()) {
            System.out.println("Payment successful, calling savePaymentToDatabase...");
            savePaymentToDatabase(request, response);
        } else {
            System.out.println("Payment failed, NOT saving to database");
        }
        
        System.out.println("=== PAYMENT SERVICE PROCESS END ===");
        return response;
    }
    
    private void savePaymentToDatabase(PaymentRequest request, PaymentResponse response) {
        try {
            System.out.println("=== SAVE PAYMENT TO DB START ===");
            System.out.println("Request BookingId: " + request.getBookingId());
            
            Payment payment = new Payment();
            payment.setTransactionId(response.getTransactionId());
            payment.setPaymentMethod(request.getPaymentMethod());
            payment.setAmount(request.getAmount());
            payment.setStatus("SUCCESS");
            
            // Kart numarasını maskele (sadece son 4 hane)
            if (request.getCardNumber() != null && !request.getCardNumber().isEmpty()) {
                String maskedCard = maskCardNumber(request.getCardNumber());
                payment.setMaskedCardNumber(maskedCard);
            }
            
            // Booking ile ilişkilendir
            if (request.getBookingId() != null && !request.getBookingId().isEmpty()) {
                System.out.println("Searching for booking with ID: " + request.getBookingId());
                Optional<Booking> bookingOpt = bookingJpaRepository.findById(request.getBookingId());
                System.out.println("Booking found: " + bookingOpt.isPresent());
                if (bookingOpt.isPresent()) {
                    payment.setBooking(bookingOpt.get());
                    System.out.println("Payment linked to booking: " + request.getBookingId());
                } else {
                    System.out.println("WARNING: Booking not found with ID: " + request.getBookingId());
                }
            } else {
                System.out.println("WARNING: BookingId is NULL or empty!");
            }
            
            String paymentId = paymentRepository.savePayment(payment);
            System.out.println("Payment saved with ID: " + paymentId);
            
        } catch (Exception e) {
            System.err.println("Error saving payment to database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        String lastFour = cardNumber.substring(cardNumber.length() - 4);
        return "****-****-****-" + lastFour;
    }

    public List<String> getAvailablePaymentMethods() {
        List<String> methods = new ArrayList<>();
        for (PaymentAdapter adapter : paymentAdapters) {
            methods.add(adapter.getPaymentMethodName());
        }
        return methods;
    }

    private PaymentAdapter findAdapter(String paymentMethod) {
        for (PaymentAdapter adapter : paymentAdapters) {
            if (adapter.supports(paymentMethod)) {
                return adapter;
            }
        }
        return null;
    }
}

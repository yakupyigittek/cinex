package com.example.repository.impl;

import com.example.model.entity.Payment;
import com.example.repository.PaymentJpaRepository;
import com.example.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Primary
@Transactional
public class SQLitePaymentRepository implements PaymentRepository {
    
    @Autowired
    private PaymentJpaRepository paymentJpaRepository;

    @Override
    public String savePayment(Payment payment) {
        System.out.println("=== PAYMENT REPOSITORY SAVE START ===");
        String paymentId = payment.getPaymentId();
        if (paymentId == null || paymentId.isEmpty()) {
            paymentId = UUID.randomUUID().toString();
            payment.setPaymentId(paymentId);
            System.out.println("Generated new Payment ID: " + paymentId);
        }
        
        System.out.println("Payment ID: " + payment.getPaymentId());
        System.out.println("Transaction ID: " + payment.getTransactionId());
        System.out.println("Amount: " + payment.getAmount());
        System.out.println("Payment Method: " + payment.getPaymentMethod());
        
        Payment saved = paymentJpaRepository.save(payment);
        System.out.println("Payment saved to JPA");
        System.out.println("Saved Payment ID: " + saved.getPaymentId());
        System.out.println("=== PAYMENT REPOSITORY SAVE END ===");
        return paymentId;
    }

    @Override
    public Optional<Payment> findById(String paymentId) {
        return paymentJpaRepository.findById(paymentId);
    }

    @Override
    public Optional<Payment> findByBookingId(String bookingId) {
        return paymentJpaRepository.findByBooking_BookingId(bookingId);
    }

    @Override
    public List<Payment> findAll() {
        return paymentJpaRepository.findAll();
    }
}

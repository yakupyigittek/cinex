package com.example.repository;

import com.example.model.entity.Payment;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository {
    String savePayment(Payment payment);
    Optional<Payment> findById(String paymentId);
    Optional<Payment> findByBookingId(String bookingId);
    List<Payment> findAll();
}

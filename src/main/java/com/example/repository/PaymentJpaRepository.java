package com.example.repository;

import com.example.model.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentJpaRepository extends JpaRepository<Payment, String> {
    Optional<Payment> findByBooking_BookingId(String bookingId);
}

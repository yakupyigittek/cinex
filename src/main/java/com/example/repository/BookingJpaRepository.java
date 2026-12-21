package com.example.repository;

import com.example.model.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingJpaRepository extends JpaRepository<Booking, String> {
    List<Booking> findByMovie(String movie);
    List<Booking> findByStatus(String status);
}

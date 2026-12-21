package com.example.repository;

import com.example.model.entity.SeatBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SeatBookingJpaRepository extends JpaRepository<SeatBooking, Long> {
    List<SeatBooking> findByMovieAndDateAndTime(String movie, String date, String time);
    boolean existsByMovieAndDateAndTimeAndSeatNumber(String movie, String date, String time, String seatNumber);
    void deleteByMovieAndDateAndTimeAndSeatNumber(String movie, String date, String time, String seatNumber);
    void deleteByBookingId(String bookingId);
}

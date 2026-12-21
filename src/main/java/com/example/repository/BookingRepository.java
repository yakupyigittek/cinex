package com.example.repository;

import com.example.dto.BookingSummaryRequest;
import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    String saveBooking(BookingSummaryRequest booking);
    Optional<BookingSummaryRequest> findById(String bookingId);
    List<BookingSummaryRequest> findAll();
    List<BookingSummaryRequest> findByMovie(String movie);
    boolean cancelBooking(String bookingId);
}

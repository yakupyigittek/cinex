package com.example.repository.impl;

import com.example.dto.BookingSummaryRequest;
import com.example.repository.BookingRepository;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryBookingRepository implements BookingRepository {
    private final Map<String, BookingSummaryRequest> bookings = new ConcurrentHashMap<>();

    @Override
    public String saveBooking(BookingSummaryRequest booking) {
        String bookingId = UUID.randomUUID().toString();
        booking.setBookingId(bookingId);
        bookings.put(bookingId, booking);
        return bookingId;
    }

    @Override
    public Optional<BookingSummaryRequest> findById(String bookingId) {
        return Optional.ofNullable(bookings.get(bookingId));
    }

    @Override
    public List<BookingSummaryRequest> findAll() {
        return new ArrayList<>(bookings.values());
    }

    @Override
    public List<BookingSummaryRequest> findByMovie(String movie) {
        List<BookingSummaryRequest> result = new ArrayList<>();
        for (BookingSummaryRequest booking : bookings.values()) {
            if (movie.equals(booking.getMovie())) {
                result.add(booking);
            }
        }
        return result;
    }

    @Override
    public boolean cancelBooking(String bookingId) {
        return bookings.remove(bookingId) != null;
    }
}

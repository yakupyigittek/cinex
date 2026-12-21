package com.example.controller;

import com.example.dto.BookingSummaryRequest;
import com.example.service.BookingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/summary/{bookingId}")
    public ResponseEntity<?> getBookingSummary(@PathVariable String bookingId) {
        Optional<BookingSummaryRequest> booking = bookingService.getBookingById(bookingId);
        if (booking.isPresent()) {
            return ResponseEntity.ok(booking.get());
        } else {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Rezervasyon bulunamadı");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @GetMapping("/history")
    public ResponseEntity<List<BookingSummaryRequest>> getBookingHistory() {
        List<BookingSummaryRequest> bookings = bookingService.getAllBookings();
        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/history/movie/{movie}")
    public ResponseEntity<List<BookingSummaryRequest>> getBookingsByMovie(@PathVariable String movie) {
        List<BookingSummaryRequest> bookings = bookingService.getBookingsByMovie(movie);
        return ResponseEntity.ok(bookings);
    }

    @PostMapping("/cancel/{bookingId}")
    public ResponseEntity<Map<String, Object>> cancelBooking(@PathVariable String bookingId) {
        boolean cancelled = bookingService.cancelBooking(bookingId);
        Map<String, Object> response = new HashMap<>();
        if (cancelled) {
            response.put("success", true);
            response.put("message", "Rezervasyon başarıyla iptal edildi");
        } else {
            response.put("success", false);
            response.put("message", "Rezervasyon iptal edilemedi");
        }
        return ResponseEntity.ok(response);
    }
}

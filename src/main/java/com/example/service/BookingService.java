package com.example.service;

import com.example.service.booking.BookingBuilder;
import com.example.dto.BookingSummaryRequest;
import com.example.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BookingService {
    private final BookingRepository bookingRepository;

    public BookingService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    public String createBooking(String movie, String movieImage, String date, String time, 
                               List<String> seats, double totalPrice, String paymentMethod, 
                               String transactionId) {
        System.out.println("=== BOOKING CREATE START ===");
        System.out.println("Movie: " + movie + ", Date: " + date + ", Time: " + time);
        System.out.println("Seats: " + seats + ", Total: " + totalPrice);
        
        BookingSummaryRequest booking = new BookingBuilder()
            .movie(movie)
            .movieImage(movieImage)
            .date(date)
            .time(time)
            .seats(seats)
            .totalPrice(totalPrice)
            .paymentMethod(paymentMethod)
            .transactionId(transactionId)
            .status("PENDING")  // Start with PENDING, will be CONFIRMED after payment
            .build();

        String bookingId = bookingRepository.saveBooking(booking);
        System.out.println("Booking saved with ID: " + bookingId);
        System.out.println("=== BOOKING CREATE END ===");
        return bookingId;
    }

    // Persist changes to an existing booking (status, transactionId, etc.)
    public void updateBooking(BookingSummaryRequest booking) {
        bookingRepository.saveBooking(booking);
    }

    public Optional<BookingSummaryRequest> getBookingById(String bookingId) {
        return bookingRepository.findById(bookingId);
    }

    public List<BookingSummaryRequest> getAllBookings() {
        return bookingRepository.findAll();
    }

    public List<BookingSummaryRequest> getBookingsByMovie(String movie) {
        return bookingRepository.findByMovie(movie);
    }

    public boolean cancelBooking(String bookingId) {
        Optional<BookingSummaryRequest> booking = bookingRepository.findById(bookingId);
        if (booking.isPresent() && !"CANCELLED".equals(booking.get().getStatus())) {
            return bookingRepository.cancelBooking(bookingId);
        }
        return false;
    }
}

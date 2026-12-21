package com.example.repository.impl;

import com.example.dto.BookingSummaryRequest;
import com.example.model.entity.Booking;
import com.example.repository.BookingJpaRepository;
import com.example.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@Primary
@Transactional
public class SQLiteBookingRepository implements BookingRepository {
    
    @Autowired
    private BookingJpaRepository bookingJpaRepository;

    @Override
    public String saveBooking(BookingSummaryRequest bookingRequest) {
        System.out.println("=== REPOSITORY SAVE START ===");
        String bookingId = bookingRequest.getBookingId();
        if (bookingId == null || bookingId.isEmpty()) {
            bookingId = UUID.randomUUID().toString();
            bookingRequest.setBookingId(bookingId);
            System.out.println("Generated new ID: " + bookingId);
        }
        
        Booking booking = convertToEntity(bookingRequest);
        System.out.println("Entity converted, saving...");
        System.out.println("Booking ID: " + booking.getBookingId());
        System.out.println("Movie: " + booking.getMovie());
        System.out.println("Seats count: " + (booking.getSeats() != null ? booking.getSeats().size() : 0));
        
        Booking saved = bookingJpaRepository.save(booking);
        System.out.println("Booking saved to JPA");
        System.out.println("Saved ID: " + saved.getBookingId());
        System.out.println("=== REPOSITORY SAVE END ===");
        return bookingId;
    }

    @Override
    public Optional<BookingSummaryRequest> findById(String bookingId) {
        return bookingJpaRepository.findById(bookingId)
                .map(this::convertToDTO);
    }

    @Override
    public List<BookingSummaryRequest> findAll() {
        return bookingJpaRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingSummaryRequest> findByMovie(String movie) {
        return bookingJpaRepository.findByMovie(movie)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public boolean cancelBooking(String bookingId) {
        if (bookingJpaRepository.existsById(bookingId)) {
            bookingJpaRepository.deleteById(bookingId);
            return true;
        }
        return false;
    }
    
    private Booking convertToEntity(BookingSummaryRequest dto) {
        Booking booking = new Booking();
        booking.setBookingId(dto.getBookingId());
        booking.setMovie(dto.getMovie());
        booking.setMovieImage(dto.getMovieImage());
        booking.setDate(dto.getDate());
        booking.setTime(dto.getTime());
        booking.setSeats(dto.getSeats());
        booking.setTotalPrice(dto.getTotalPrice());
        booking.setStatus(dto.getStatus() != null ? dto.getStatus() : "PENDING");
        booking.setCreatedAt(java.time.LocalDateTime.now());
        booking.setUpdatedAt(java.time.LocalDateTime.now());
        return booking;
    }
    
    private BookingSummaryRequest convertToDTO(Booking entity) {
        BookingSummaryRequest dto = new BookingSummaryRequest();
        dto.setBookingId(entity.getBookingId());
        dto.setMovie(entity.getMovie());
        dto.setMovieImage(entity.getMovieImage());
        dto.setDate(entity.getDate());
        dto.setTime(entity.getTime());
        dto.setSeats(entity.getSeats());
        dto.setTotalPrice(entity.getTotalPrice());
        dto.setStatus(entity.getStatus());
        
        // Payment bilgilerini Payment entity'sinden al
        if (entity.getPayment() != null) {
            dto.setPaymentMethod(entity.getPayment().getPaymentMethod());
            dto.setTransactionId(entity.getPayment().getTransactionId());
        }
        
        return dto;
    }
}

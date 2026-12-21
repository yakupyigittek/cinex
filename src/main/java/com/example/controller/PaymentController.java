package com.example.controller;

import com.example.dto.PaymentRequest;
import com.example.dto.PaymentResponse;
import com.example.dto.BookingSummaryRequest;
import com.example.service.BookingService;
import com.example.service.PaymentService;
import com.example.service.SeatService;
import com.example.service.MovieService;
import com.example.model.MovieResponse;
import com.example.model.DateTimeResponse;
import com.example.model.SeatSummaryResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    private final PaymentService paymentService;
    private final BookingService bookingService;
    private final SeatService seatService;
    private final MovieService movieService;
    private final CineXController cineXController;

    // Session storage (shared with CineXController)
    private static String sessionMovie;
    private static String sessionMovieImage;
    private static String sessionDate;
    private static String sessionTime;
    private static List<String> sessionSeats;
    private static double sessionTotalPrice;

    public PaymentController(PaymentService paymentService, BookingService bookingService, 
                            SeatService seatService, MovieService movieService, CineXController cineXController) {
        this.paymentService = paymentService;
        this.bookingService = bookingService;
        this.seatService = seatService;
        this.movieService = movieService;
        this.cineXController = cineXController;
    }

    @PostMapping("/process")
    public ResponseEntity<PaymentResponse> processPayment(@RequestBody PaymentRequest request) {
        try {
            System.out.println("=== PAYMENT PROCESS START ===");
            System.out.println("Request BookingId: " + request.getBookingId());
            
            // For legacy requests with real bookingId (not temp-), use old flow
            if (request.getBookingId() != null && !request.getBookingId().isEmpty() 
                    && !request.getBookingId().startsWith("temp-")) {
                System.out.println("Using existing booking flow");
                return processExistingBooking(request);
            }
            
            // For temp- bookingId, need to create booking first
            System.out.println("temp- bookingId detected, creating booking with session data");
            
            try {
                // Get session data from endpoints
                // This is a workaround - ideally frontend should send all data
                // We'll fetch movie, datetime, and seats data
                return createBookingAndProcessPayment(request);
            } catch (Exception e) {
                System.err.println("Error creating booking: " + e.getMessage());
                e.printStackTrace();
                
                // Fallback: just process payment without booking link
                PaymentResponse response = paymentService.processPayment(request);
                if (response.isSuccess()) {
                    response.setMessage("Ödeme başarılı ama rezervasyon oluşturulamadı!");
                }
                return ResponseEntity.ok(response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            PaymentResponse errorResponse = new PaymentResponse();
            errorResponse.setSuccess(false);
            errorResponse.setMessage("Ödeme işlemi sırasında hata: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    private ResponseEntity<PaymentResponse> createBookingAndProcessPayment(PaymentRequest paymentRequest) {
        System.out.println("Creating booking from session data...");
        
        try {
            // Get session data from CineXController endpoints
            // We'll create the booking with session data
            MovieResponse movieData = cineXController.getSelectedMovie();
            if (movieData == null || movieData.getMovie() == null) {
                throw new IllegalStateException("Film bilgisi bulunamadı");
            }
            
            DateTimeResponse dateTimeData = cineXController.getSelectedDateTime();
            if (dateTimeData == null || dateTimeData.getDate() == null) {
                throw new IllegalStateException("Tarih/saat bilgisi bulunamadı");
            }
            
            SeatSummaryResponse seatData = cineXController.getSeatSummary();
            if (seatData == null || seatData.getSelectedSeats() == null || seatData.getSelectedSeats().isEmpty()) {
                throw new IllegalStateException("Koltuk bilgisi bulunamadı");
            }
            
            System.out.println("Session data retrieved successfully");
            System.out.println("Movie: " + movieData.getMovie());
            System.out.println("Seats: " + seatData.getSelectedSeats());
            
            // Create booking first
            String bookingId = bookingService.createBooking(
                movieData.getMovie(),
                movieData.getImage(),
                dateTimeData.getDate(),
                dateTimeData.getTime(),
                seatData.getSelectedSeats(),
                seatData.getTotalPrice(),
                paymentRequest.getPaymentMethod(),
                null // transactionId will be set after payment
            );
            
            System.out.println("Booking created with ID: " + bookingId);
            
            // Set bookingId in payment request
            paymentRequest.setBookingId(bookingId);
            
            // Process payment with bookingId
            PaymentResponse response = paymentService.processPayment(paymentRequest);
            
            if (response.isSuccess()) {
                // Update booking to CONFIRMED
                bookingService.getBookingById(bookingId).ifPresent(booking -> {
                    booking.setStatus("CONFIRMED");
                    bookingService.updateBooking(booking);
                    
                    // Book seats
                    for (String seat : seatData.getSelectedSeats()) {
                        try {
                            seatService.bookSeat(seat, movieData.getMovie(), dateTimeData.getDate(), dateTimeData.getTime());
                        } catch (IllegalStateException ex) {
                            // Ignore if already booked
                        }
                    }
                });
                
                response.setBookingId(bookingId);
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("Error creating booking from session: " + e.getMessage());
            e.printStackTrace();
            
            PaymentResponse errorResponse = new PaymentResponse();
            errorResponse.setSuccess(false);
            errorResponse.setMessage("Rezervasyon oluşturulamadı: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    private ResponseEntity<PaymentResponse> processExistingBooking(PaymentRequest request) {
        try {
            PaymentResponse response = paymentService.processPayment(request);
            
            if (response.isSuccess()) {
                String bookingId = request.getBookingId();
                bookingService.getBookingById(bookingId).ifPresent(booking -> {
                    booking.setStatus("CONFIRMED");
                    booking.setTransactionId(response.getTransactionId());
                    booking.setPaymentMethod(request.getPaymentMethod());
                    bookingService.updateBooking(booking);

                    for (String seat : booking.getSeats()) {
                        try {
                            seatService.bookSeat(seat, booking.getMovie(), booking.getDate(), booking.getTime());
                        } catch (IllegalStateException ex) {
                            // Ignore if already booked
                        }
                    }
                });
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            PaymentResponse errorResponse = new PaymentResponse();
            errorResponse.setSuccess(false);
            errorResponse.setMessage("Ödeme işlemi sırasında hata: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    private String createBookingFromSession(PaymentRequest paymentRequest, String transactionId) {
        // We need to fetch current session data from CineXController endpoints
        // This is a fallback - the proper way is to use /api/payment/process-with-booking
        
        try {
            // This won't work because we can't call ourselves, but we need another approach
            // Let's just throw a more helpful error
            throw new IllegalStateException(
                "Lütfen rezervasyon bilgilerini ödeme ile birlikte gönderin. " +
                "Frontend /api/payment/process-with-booking endpoint'ini kullanmalı."
            );
        } catch (Exception e) {
            throw new IllegalStateException("Rezervasyon bilgileri eksik: " + e.getMessage());
        }
    }

    @GetMapping("/methods")
    public ResponseEntity<Map<String, Object>> getPaymentMethods() {
        List<String> methods = paymentService.getAvailablePaymentMethods();
        Map<String, Object> response = new HashMap<>();
        response.put("methods", methods);
        response.put("count", methods.size());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/test-last-payment")
    public ResponseEntity<String> testLastPayment() {
        // Test endpoint to check if payments are being saved with booking_id
        return ResponseEntity.ok("Check console logs for payment details");
    }
    
    // Helper method to accept booking data with payment
    @PostMapping("/process-with-booking")
    public ResponseEntity<PaymentResponse> processPaymentWithBooking(
            @RequestBody Map<String, Object> requestData) {
        System.out.println("=== PAYMENT PROCESS-WITH-BOOKING START ===");
        System.out.println("Request received: " + requestData.keySet());
        
        try {
            // Extract payment info
            PaymentRequest paymentRequest = new PaymentRequest();
            paymentRequest.setPaymentMethod((String) requestData.get("paymentMethod"));
            paymentRequest.setAmount(((Number) requestData.get("amount")).doubleValue());
            paymentRequest.setCardNumber((String) requestData.get("cardNumber"));
            paymentRequest.setCardHolderName((String) requestData.get("cardHolderName"));
            paymentRequest.setExpiryDate((String) requestData.get("expiryDate"));
            paymentRequest.setCvv((String) requestData.get("cvv"));
            
            System.out.println("Payment method: " + paymentRequest.getPaymentMethod());
            
            // Extract booking info
            String movie = (String) requestData.get("movie");
            String movieImage = (String) requestData.get("movieImage");
            String date = (String) requestData.get("date");
            String time = (String) requestData.get("time");
            @SuppressWarnings("unchecked")
            List<String> seats = (List<String>) requestData.get("seats");
            double totalPrice = ((Number) requestData.get("totalPrice")).doubleValue();
            
            System.out.println("Movie: " + movie + ", Date: " + date);
            System.out.println("Seats: " + seats + ", Total: " + totalPrice);
            
            // Create booking first to get bookingId
            System.out.println("Creating booking first...");
            String bookingId = bookingService.createBooking(
                movie, movieImage, date, time, seats, totalPrice,
                paymentRequest.getPaymentMethod(), null // transactionId will be set after payment
            );
            System.out.println("Booking created with ID: " + bookingId);
            
            // Set bookingId in payment request
            paymentRequest.setBookingId(bookingId);
            
            // Process payment with bookingId
            PaymentResponse response = paymentService.processPayment(paymentRequest);
            System.out.println("Payment processed: success=" + response.isSuccess());
            
            if (response.isSuccess()) {
                System.out.println("Payment successful, updating booking...");
                
                // Update to CONFIRMED
                bookingService.getBookingById(bookingId).ifPresent(booking -> {
                    System.out.println("Found booking, updating to CONFIRMED");
                    booking.setStatus("CONFIRMED");
                    bookingService.updateBooking(booking);
                    
                    // Book seats
                    for (String seat : seats) {
                        try {
                            seatService.bookSeat(seat, movie, date, time);
                        } catch (IllegalStateException ex) {
                            // Ignore if already booked
                        }
                    }
                });
                
                response.setBookingId(bookingId);
            } else {
                System.out.println("Payment failed: " + response.getMessage());
            }
            
            System.out.println("=== PAYMENT PROCESS-WITH-BOOKING END ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("=== PAYMENT ERROR ===");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.err.println("=== END ERROR ===");
            
            PaymentResponse errorResponse = new PaymentResponse();
            errorResponse.setSuccess(false);
            errorResponse.setMessage("Ödeme ve rezervasyon sırasında hata: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}

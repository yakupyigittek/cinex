package com.example.controller;

import com.example.model.*;
import com.example.service.MovieService;
import com.example.service.SeatService;
import com.example.service.BookingService;
import com.example.service.pricing.PricingStrategy;
import com.example.service.pricing.NormalPriceStrategy;
import com.example.service.movie.ConcreteDateTimeFactory;
import com.example.service.movie.DateTimeFactory;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.*;

@RestController
@RequestMapping("/api")
public class CineXController {

    // Backward compatibility - maintaining existing state for current endpoints
    private String selectedMovie;
    private String selectedMovieImage;
    private String selectedDate;
    private String selectedTime;
    private List<String> selectedSeats = new ArrayList<>();
    private static final int SEAT_PRICE = 100;

    // Service layer dependencies
    private final MovieService movieService;
    private final SeatService seatService;
    private final BookingService bookingService;
    private final MovieBookingFacade bookingFacade;
    private final DateTimeFactory dateTimeFactory;
    private final PricingStrategy pricingStrategy;

    public CineXController(MovieService movieService, SeatService seatService, 
                          BookingService bookingService) {
        this.movieService = movieService;
        this.seatService = seatService;
        this.bookingService = bookingService;
        this.bookingFacade = new MovieBookingFacade();
        this.dateTimeFactory = new ConcreteDateTimeFactory();
        this.pricingStrategy = new NormalPriceStrategy();
    }

    @PostMapping("/movies/select")
    public ResponseEntity<?> selectMovie(@RequestBody MovieRequest movieRequest) {
        try {
            if (movieRequest == null || movieRequest.getMovie() == null) {
                return ResponseEntity.badRequest().body("Film bilgisi boş olamaz");
            }

            this.selectedMovie = movieRequest.getMovie();
            this.selectedMovieImage = movieRequest.getImage();
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Film başarıyla seçildi");
            response.put("movie", selectedMovie);
            response.put("image", selectedMovieImage);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Film seçimi hatası: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Film seçiminde hata: " + e.getMessage());
        }
    }
    
    @GetMapping("/movies/selected")
    public MovieResponse getSelectedMovie() {
        return new MovieResponse(selectedMovie, selectedMovieImage);
    }

    @PostMapping("/datetime/select")
    public void selectDateTime(@RequestBody DateTimeRequest dateTimeRequest) {
        // Using Factory Pattern
        DateTimeRequest request = dateTimeFactory.createRequest();
        request.setDate(dateTimeRequest.getDate());
        request.setTime(dateTimeRequest.getTime());
        
        this.selectedDate = request.getDate();
        this.selectedTime = request.getTime();
    }

    @GetMapping("/datetime/selected")
    public DateTimeResponse getSelectedDateTime() {
        // Using Factory Pattern
        return dateTimeFactory.createResponse(selectedDate, selectedTime);
    }

    @PostMapping("/seats/select")
    public void selectSeat(@RequestBody SeatRequest seatRequest) {
        if (seatRequest.isAdd()) {
            selectedSeats.add(seatRequest.getSeatNumber());
        } else {
            selectedSeats.remove(seatRequest.getSeatNumber());
        }
    }

    @GetMapping("/seats/summary")
    public SeatSummaryResponse getSeatSummary() {
        // Using Strategy Pattern for pricing
        double baseAmount = SEAT_PRICE * selectedSeats.size();
        double totalPrice = pricingStrategy.calculatePrice(baseAmount);
        return new SeatSummaryResponse(selectedSeats, (int) totalPrice);
    }
    
    // Create booking before payment - returns bookingId
    @PostMapping("/booking/create")
    public ResponseEntity<Map<String, Object>> createBooking() {
        try {
            if (selectedMovie == null || selectedDate == null || selectedTime == null || selectedSeats.isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Film, tarih, saat veya koltuk seçimi eksik");
                return ResponseEntity.badRequest().body(error);
            }
            
            double baseAmount = SEAT_PRICE * selectedSeats.size();
            double totalPrice = pricingStrategy.calculatePrice(baseAmount);
            
            // Create booking with PENDING status
            String bookingId = bookingService.createBooking(
                selectedMovie,
                selectedMovieImage,
                selectedDate,
                selectedTime,
                new ArrayList<>(selectedSeats),
                totalPrice,
                null, // paymentMethod will be set during payment
                null  // transactionId will be set during payment
            );
            
            // Update status to PENDING (createBooking sets it to CONFIRMED, we need PENDING)
            bookingService.getBookingById(bookingId).ifPresent(booking -> {
                booking.setStatus("PENDING");
                bookingService.updateBooking(booking);
            });
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("bookingId", bookingId);
            response.put("movie", selectedMovie);
            response.put("date", selectedDate);
            response.put("time", selectedTime);
            response.put("seats", selectedSeats);
            response.put("totalPrice", totalPrice);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Rezervasyon oluşturulamadı: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    @GetMapping("/")
    public void home(HttpServletResponse response)throws IOException {
    	response.sendRedirect("/index.html");
    }

    @GetMapping("/bilet_bilgileri")
    public void ticketInfo(HttpServletResponse response) throws IOException {
        response.sendRedirect("/bilet_bilgileri.html");
    }

    @GetMapping("/koltuk_ekrani")
    public void seatSelection(HttpServletResponse response) throws IOException{
    	response.sendRedirect("/koltuk_ekrani.html");
    }

    @GetMapping("/odeme")
    public void payment(HttpServletResponse response) throws IOException {
        response.sendRedirect("/odeme.html");
    }

    @GetMapping("/rezervasyon_ozeti")
    public void bookingSummary(HttpServletResponse response) throws IOException {
        response.sendRedirect("/rezervasyon_ozeti.html");
    }

    @GetMapping("/hakkimizda")
    public void about(HttpServletResponse response) throws IOException {
        response.sendRedirect("/hakkimizda.html");
    }

    @GetMapping("/profil")
    public void profile(HttpServletResponse response) throws IOException {
        response.sendRedirect("/profil.html");
    }

    @GetMapping("/iletisim")
    public void contact(HttpServletResponse response) throws IOException {
        response.sendRedirect("/iletisim.html");
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Bir hata oluştu: " + e.getMessage());
    }
}
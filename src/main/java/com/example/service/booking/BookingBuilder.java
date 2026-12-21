package com.example.service.booking;

import com.example.dto.BookingSummaryRequest;
import java.util.List;

public class BookingBuilder {
    private final BookingSummaryRequest booking;

    public BookingBuilder() {
        this.booking = new BookingSummaryRequest();
        this.booking.setStatus("PENDING");
    }

    public BookingBuilder movie(String movie) {
        booking.setMovie(movie);
        return this;
    }

    public BookingBuilder movieImage(String movieImage) {
        booking.setMovieImage(movieImage);
        return this;
    }

    public BookingBuilder date(String date) {
        booking.setDate(date);
        return this;
    }

    public BookingBuilder time(String time) {
        booking.setTime(time);
        return this;
    }

    public BookingBuilder seats(List<String> seats) {
        booking.setSeats(seats);
        return this;
    }

    public BookingBuilder totalPrice(double totalPrice) {
        booking.setTotalPrice(totalPrice);
        return this;
    }

    public BookingBuilder paymentMethod(String paymentMethod) {
        booking.setPaymentMethod(paymentMethod);
        return this;
    }

    public BookingBuilder transactionId(String transactionId) {
        booking.setTransactionId(transactionId);
        return this;
    }

    public BookingBuilder status(String status) {
        booking.setStatus(status);
        return this;
    }

    public BookingSummaryRequest build() {
        return booking;
    }
}

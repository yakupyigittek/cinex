package com.example.model;

import com.example.service.movie.DateTimeFactory;
import com.example.service.movie.ConcreteDateTimeFactory;

import java.util.List;

public class MovieBookingFacade {
    private final MovieRequest movieRequest;
    private final SeatRequest seatRequest;
    private final DateTimeFactory dateTimeFactory;
    private SeatSummaryResponse seatSummary;

    public MovieBookingFacade() {
        this.movieRequest = MovieRequest.getInstance();
        this.seatRequest = new SeatRequest();
        this.dateTimeFactory = new ConcreteDateTimeFactory();
    }

    public boolean createBooking(String movieName, String showDate, String showTime, List<String> seats) {
        try {
            movieRequest.setMovie(movieName);

            DateTimeRequest dateTimeRequest = dateTimeFactory.createRequest();
            dateTimeRequest.setDate(showDate);
            dateTimeRequest.setTime(showTime);

            int totalPrice = 0;
            for (String seat : seats) {
                seatRequest.setSeatNumber(seat);
                seatRequest.setAdd(true);
                totalPrice += 50; 
            }

            seatSummary = new SeatSummaryResponse(seats, totalPrice);

            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public SeatSummaryResponse getBookingSummary() {
        return seatSummary;
    }
}
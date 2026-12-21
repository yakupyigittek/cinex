package com.example.repository.impl;

import com.example.model.entity.SeatBooking;
import com.example.repository.SeatBookingJpaRepository;
import com.example.repository.SeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
@Primary
public class SQLiteSeatRepository implements SeatRepository {
    
    @Autowired
    private SeatBookingJpaRepository seatBookingJpaRepository;

    @Override
    public boolean isSeatAvailable(String seatNumber, String movie, String date, String time) {
        return !seatBookingJpaRepository.existsByMovieAndDateAndTimeAndSeatNumber(
                movie, date, time, seatNumber);
    }

    @Override
    @Transactional
    public void bookSeat(String seatNumber, String movie, String date, String time) {
        if (!isSeatAvailable(seatNumber, movie, date, time)) {
            throw new IllegalStateException("Seat " + seatNumber + " is already booked");
        }
        
        SeatBooking seatBooking = new SeatBooking(movie, date, time, seatNumber);
        seatBookingJpaRepository.save(seatBooking);
    }

    @Override
    @Transactional
    public void releaseSeat(String seatNumber, String movie, String date, String time) {
        seatBookingJpaRepository.deleteByMovieAndDateAndTimeAndSeatNumber(
                movie, date, time, seatNumber);
    }

    @Override
    public Set<String> getBookedSeats(String movie, String date, String time) {
        return seatBookingJpaRepository.findByMovieAndDateAndTime(movie, date, time)
                .stream()
                .map(SeatBooking::getSeatNumber)
                .collect(Collectors.toSet());
    }

    @Override
    public List<String> getAllSeats() {
        // Generate standard cinema seat layout: A1-F10 (6 rows x 10 columns)
        List<String> allSeats = new ArrayList<>();
        char[] rows = {'A', 'B', 'C', 'D', 'E', 'F'};
        for (char row : rows) {
            for (int col = 1; col <= 10; col++) {
                allSeats.add(row + String.valueOf(col));
            }
        }
        return allSeats;
    }
}

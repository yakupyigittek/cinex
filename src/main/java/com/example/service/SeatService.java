package com.example.service;

import com.example.model.SeatObserver;
import com.example.model.SeatBookingObserver;
import com.example.model.SeatRequest;
import com.example.repository.SeatRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class SeatService {
    private final SeatRepository seatRepository;
    private final SeatRequest seatRequest;

    public SeatService(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
        this.seatRequest = new SeatRequest();
        // Register observer
        SeatObserver observer = new SeatBookingObserver("SeatService");
        this.seatRequest.attach(observer);
    }

    public boolean isSeatAvailable(String seatNumber, String movie, String date, String time) {
        return seatRepository.isSeatAvailable(seatNumber, movie, date, time);
    }

    public void bookSeat(String seatNumber, String movie, String date, String time) {
        if (isSeatAvailable(seatNumber, movie, date, time)) {
            seatRepository.bookSeat(seatNumber, movie, date, time);
            seatRequest.setSeatNumber(seatNumber);
            seatRequest.setAdd(true);
        }
    }

    public void releaseSeat(String seatNumber, String movie, String date, String time) {
        seatRepository.releaseSeat(seatNumber, movie, date, time);
        seatRequest.setSeatNumber(seatNumber);
        seatRequest.setAdd(false);
    }

    public Set<String> getBookedSeats(String movie, String date, String time) {
        return seatRepository.getBookedSeats(movie, date, time);
    }

    public List<String> getAllSeats() {
        return seatRepository.getAllSeats();
    }
}

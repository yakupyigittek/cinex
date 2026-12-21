package com.example.repository.impl;

import com.example.repository.SeatRepository;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemorySeatRepository implements SeatRepository {
    private final Map<String, Set<String>> bookedSeats = new ConcurrentHashMap<>();

    private String createKey(String movie, String date, String time) {
        return movie + "|" + date + "|" + time;
    }

    @Override
    public boolean isSeatAvailable(String seatNumber, String movie, String date, String time) {
        String key = createKey(movie, date, time);
        Set<String> booked = bookedSeats.getOrDefault(key, new HashSet<>());
        return !booked.contains(seatNumber);
    }

    @Override
    public void bookSeat(String seatNumber, String movie, String date, String time) {
        String key = createKey(movie, date, time);
        bookedSeats.computeIfAbsent(key, k -> new HashSet<>()).add(seatNumber);
    }

    @Override
    public void releaseSeat(String seatNumber, String movie, String date, String time) {
        String key = createKey(movie, date, time);
        Set<String> booked = bookedSeats.get(key);
        if (booked != null) {
            booked.remove(seatNumber);
        }
    }

    @Override
    public Set<String> getBookedSeats(String movie, String date, String time) {
        String key = createKey(movie, date, time);
        return bookedSeats.getOrDefault(key, new HashSet<>());
    }

    @Override
    public List<String> getAllSeats() {
        List<String> allSeats = new ArrayList<>();
        for (int row = 0; row < 6; row++) {
            for (int col = 1; col <= 10; col++) {
                allSeats.add(String.valueOf((char) ('A' + row)) + col);
            }
        }
        return allSeats;
    }
}

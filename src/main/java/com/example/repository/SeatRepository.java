package com.example.repository;

import java.util.List;
import java.util.Set;

public interface SeatRepository {
    boolean isSeatAvailable(String seatNumber, String movie, String date, String time);
    void bookSeat(String seatNumber, String movie, String date, String time);
    void releaseSeat(String seatNumber, String movie, String date, String time);
    Set<String> getBookedSeats(String movie, String date, String time);
    List<String> getAllSeats();
}

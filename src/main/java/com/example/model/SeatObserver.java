package com.example.model;

public interface SeatObserver {
    void onSeatStatusChanged(String seatNumber, boolean isAdd);
    void onPriceChanged(int newPrice);
}

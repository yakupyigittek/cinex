package com.example.model;

import java.util.List;

public class SeatSummaryResponse {
    private List<String> selectedSeats;
    private int totalPrice;

    public SeatSummaryResponse(List<String> selectedSeats, int totalPrice) {
        this.selectedSeats = selectedSeats;
        this.totalPrice = totalPrice;
    }

    public List<String> getSelectedSeats() {
        return selectedSeats;
    }

    public void setSelectedSeats(List<String> selectedSeats) {
        this.selectedSeats = selectedSeats;
    }

    public int getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(int totalPrice) {
        this.totalPrice = totalPrice;
    }
}
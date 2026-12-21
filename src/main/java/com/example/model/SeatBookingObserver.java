package com.example.model;

public class SeatBookingObserver implements SeatObserver {
    private final String observerId;
    
    public SeatBookingObserver(String observerId) {
        this.observerId = observerId;
    }
    
    @Override
    public void onSeatStatusChanged(String seatNumber, boolean isAdd) {
        String action = isAdd ? "added" : "removed";
        System.out.println("Observer " + observerId + ": Seat " + seatNumber + " was " + action);
    }
    
    @Override
    public void onPriceChanged(int newPrice) {
        System.out.println("Observer " + observerId + ": Price updated to " + newPrice);
    }
}
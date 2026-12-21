package com.example.model;

import java.util.ArrayList;
import java.util.List;

public class SeatRequest {
    private String seatNumber;
    private boolean add;
    private int price;
    private List<SeatObserver> observers = new ArrayList<>();
    
    public void attach(SeatObserver observer) {
        observers.add(observer);
    }
    
    public void detach(SeatObserver observer) {
        observers.remove(observer);
    }
    
    protected void notifySeatChange() {
        for (SeatObserver observer : observers) {
            observer.onSeatStatusChanged(seatNumber, add);
        }
    }
    
    protected void notifyPriceChange() {
        for (SeatObserver observer : observers) {
            observer.onPriceChanged(price);
        }
    }
    
    public String getSeatNumber() {
        return seatNumber;
    }
    
    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
        notifySeatChange();
    }
    
    public boolean isAdd() {
        return add;
    }
    
    public void setAdd(boolean add) {
        this.add = add;
        notifySeatChange();
    }
    
    public int getPrice() {
        return price;
    }
    
    public void setPrice(int price) {
        this.price = price;
        notifyPriceChange();
    }
}
package com.example.service.pricing;

public class BasePriceCalculator implements PriceCalculator {
    @Override
    public double calculate(double basePrice) {
        return basePrice;
    }

    @Override
    public String getDescription() {
        return "Temel Fiyat";
    }
}

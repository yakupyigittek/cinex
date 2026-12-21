package com.example.service.pricing;

public interface PriceCalculator {
    double calculate(double basePrice);
    String getDescription();
}

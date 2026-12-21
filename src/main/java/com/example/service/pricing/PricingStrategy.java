package com.example.service.pricing;

public interface PricingStrategy {
    double calculatePrice(double basePrice);
    String getStrategyName();
}

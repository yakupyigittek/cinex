package com.example.service.pricing;

public class NormalPriceStrategy implements PricingStrategy {
    @Override
    public double calculatePrice(double basePrice) {
        return basePrice;
    }

    @Override
    public String getStrategyName() {
        return "Normal";
    }
}

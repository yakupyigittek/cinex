package com.example.service.pricing;

public class VIPPriceStrategy implements PricingStrategy {
    private static final double VIP_MULTIPLIER = 1.5;

    @Override
    public double calculatePrice(double basePrice) {
        return basePrice * VIP_MULTIPLIER;
    }

    @Override
    public String getStrategyName() {
        return "VIP";
    }
}

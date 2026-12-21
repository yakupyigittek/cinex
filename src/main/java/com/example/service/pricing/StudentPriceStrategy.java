package com.example.service.pricing;

public class StudentPriceStrategy implements PricingStrategy {
    private static final double STUDENT_DISCOUNT = 0.50; // %50 indirim

    @Override
    public double calculatePrice(double basePrice) {
        return basePrice * (1 - STUDENT_DISCOUNT);
    }

    @Override
    public String getStrategyName() {
        return "Öğrenci";
    }
}

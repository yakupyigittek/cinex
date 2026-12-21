package com.example.service.pricing;

public class StudentDiscountDecorator implements PriceCalculator {
    private final PriceCalculator calculator;
    private static final double DISCOUNT_RATE = 0.25; // %25 indirim

    public StudentDiscountDecorator(PriceCalculator calculator) {
        this.calculator = calculator;
    }

    @Override
    public double calculate(double basePrice) {
        double price = calculator.calculate(basePrice);
        return price * (1 - DISCOUNT_RATE);
    }

    @Override
    public String getDescription() {
        return calculator.getDescription() + " + Öğrenci İndirimi (%25)";
    }
}

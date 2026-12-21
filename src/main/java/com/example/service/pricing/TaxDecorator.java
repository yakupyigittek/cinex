package com.example.service.pricing;

public class TaxDecorator implements PriceCalculator {
    private final PriceCalculator calculator;
    private static final double TAX_RATE = 0.18; // %18 KDV

    public TaxDecorator(PriceCalculator calculator) {
        this.calculator = calculator;
    }

    @Override
    public double calculate(double basePrice) {
        double price = calculator.calculate(basePrice);
        return price * (1 + TAX_RATE);
    }

    @Override
    public String getDescription() {
        return calculator.getDescription() + " + KDV (%18)";
    }
}

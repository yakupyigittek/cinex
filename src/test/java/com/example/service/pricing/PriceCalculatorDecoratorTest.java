package com.example.service.pricing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Decorator Pattern Testleri")
class PriceCalculatorDecoratorTest {

    private PriceCalculator basePriceCalculator;
    private PriceCalculator withStudentDiscount;
    private PriceCalculator withStudentDiscountAndTax;
    private PriceCalculator withTax;

    @BeforeEach
    void setUp() {
        // Base price calculator
        basePriceCalculator = new BasePriceCalculator();

        // Base + Student Discount
        withStudentDiscount = new StudentDiscountDecorator(basePriceCalculator);

        // Base + Tax
        withTax = new TaxDecorator(basePriceCalculator);

        // Base + Student Discount + Tax
        withStudentDiscountAndTax = new TaxDecorator(
                new StudentDiscountDecorator(basePriceCalculator)
        );
    }

    @Test
    @DisplayName("Base price calculator sadece temel fiyatı döner")
    void testBasePriceCalculator() {
        // Act
        double price = basePriceCalculator.calculate(100.0);

        // Assert
        assertEquals(100.0, price);
    }

    @Test
    @DisplayName("Student discount decorator 50% indirim uygular")
    void testStudentDiscountDecorator() {
        // Act
        double price = withStudentDiscount.calculate(100.0);

        // Assert
        // 25% indirim -> 75.0
        assertEquals(75.0, price);
    }

    @Test
    @DisplayName("Tax decorator 20% vergi ekler")
    void testTaxDecorator() {
        // Act
        double price = withTax.calculate(100.0);

        // Assert
        // 18% vergi -> 118.0
        assertEquals(118.0, price);
    }

    @Test
    @DisplayName("Student discount + Tax kombinasyonu")
    void testStudentDiscountAndTaxDecorator() {
        // Act - First discount (100 * 0.5 = 50), then tax (50 * 1.2 = 60)
        double price = withStudentDiscountAndTax.calculate(100.0);

        // Assert
        // 100 -> %25 indirim: 75, ardından %18 vergi: 88.5
        assertEquals(88.5, price);
    }

    @Test
    @DisplayName("Base price hesaplama adı")
    void testBasePriceCalculator_GetName() {
        // Act
        String name = basePriceCalculator.getDescription();

        // Assert
        assertEquals("Temel Fiyat", name);
    }

    @Test
    @DisplayName("Student discount decorator adı")
    void testStudentDiscountDecorator_GetName() {
        // Act
        String name = withStudentDiscount.getDescription();

        // Assert
        assertTrue(name.contains("Öğrenci"));
        assertTrue(name.contains("İndirimi"));
    }

    @Test
    @DisplayName("Tax decorator adı")
    void testTaxDecorator_GetName() {
        // Act
        String name = withTax.getDescription();

        // Assert
        assertTrue(name.contains("KDV"));
    }

    @Test
    @DisplayName("Sıfır fiyat decorator uygulaması")
    void testDecorators_ZeroPrice() {
        // Act
        double studentDiscountPrice = withStudentDiscount.calculate(0.0);
        double taxPrice = withTax.calculate(0.0);
        double combinedPrice = withStudentDiscountAndTax.calculate(0.0);

        // Assert
        assertEquals(0.0, studentDiscountPrice);
        assertEquals(0.0, taxPrice);
        assertEquals(0.0, combinedPrice);
    }

    @Test
    @DisplayName("Yüksek fiyat decorator uygulaması")
    void testDecorators_HighPrice() {
        // Act
        double studentDiscountPrice = withStudentDiscount.calculate(1000.0);
        double taxPrice = withTax.calculate(1000.0);
        double combinedPrice = withStudentDiscountAndTax.calculate(1000.0);

        // Assert
        // %25 indirim -> 750
        assertEquals(750.0, studentDiscountPrice);
        // %18 vergi -> 1180
        assertEquals(1180.0, taxPrice);
        // %25 indirim sonra %18 vergi -> 1000 *0.75=750, *1.18=885
        assertEquals(885.0, combinedPrice);
    }

    @Test
    @DisplayName("Multiple decorator zinciri oluşturma")
    void testMultipleDecorators_Chain() {
        // Arrange - Create a longer chain: Base + Discount + Tax + Discount
        PriceCalculator chainCalculator = new StudentDiscountDecorator(
                new TaxDecorator(
                        new StudentDiscountDecorator(basePriceCalculator)
                )
        );

        // Act
        // Base: 100
        // Discount 1: 100 * 0.75 = 75
        // Tax: 75 * 1.18 = 88.5
        // Discount 2: 88.5 * 0.75 = 66.375
        double price = chainCalculator.calculate(100.0);

        // Assert
        assertEquals(66.375, price);
    }
}

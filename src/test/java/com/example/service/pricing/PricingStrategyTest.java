package com.example.service.pricing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PricingStrategy Testleri")
class PricingStrategyTest {

    private NormalPriceStrategy normalPriceStrategy;
    private StudentPriceStrategy studentPriceStrategy;
    private VIPPriceStrategy vipPriceStrategy;

    @BeforeEach
    void setUp() {
        normalPriceStrategy = new NormalPriceStrategy();
        studentPriceStrategy = new StudentPriceStrategy();
        vipPriceStrategy = new VIPPriceStrategy();
    }

    @Test
    @DisplayName("Normal bilet fiyatı hesaplaması")
    void testNormalPriceStrategy_CalculatePrice() {
        // Act
        double price = normalPriceStrategy.calculatePrice(100.0);

        // Assert
        assertEquals(100.0, price);
    }

    @Test
    @DisplayName("Öğrenci bilet fiyatı hesaplaması (50% indirim)")
    void testStudentPriceStrategy_CalculatePrice() {
        // Act
        double price = studentPriceStrategy.calculatePrice(100.0);

        // Assert
        assertEquals(50.0, price);
    }

    @Test
    @DisplayName("VIP bilet fiyatı hesaplaması (150% ücretlendirme)")
    void testVIPPriceStrategy_CalculatePrice() {
        // Act
        double price = vipPriceStrategy.calculatePrice(100.0);

        // Assert
        assertEquals(150.0, price);
    }

    @Test
    @DisplayName("Normal fiyat stratejisi adı")
    void testNormalPriceStrategy_GetName() {
        // Act
        String name = normalPriceStrategy.getStrategyName();

        // Assert
        assertEquals("Normal", name);
    }

    @Test
    @DisplayName("Öğrenci fiyat stratejisi adı")
    void testStudentPriceStrategy_GetName() {
        // Act
        String name = studentPriceStrategy.getStrategyName();

        // Assert
        assertEquals("Öğrenci", name);
    }

    @Test
    @DisplayName("VIP fiyat stratejisi adı")
    void testVIPPriceStrategy_GetName() {
        // Act
        String name = vipPriceStrategy.getStrategyName();

        // Assert
        assertEquals("VIP", name);
    }

    @Test
    @DisplayName("Sıfır fiyat için stratejiler uygulanması")
    void testAllStrategies_ZeroPrice() {
        // Act
        double normalPrice = normalPriceStrategy.calculatePrice(0.0);
        double studentPrice = studentPriceStrategy.calculatePrice(0.0);
        double vipPrice = vipPriceStrategy.calculatePrice(0.0);

        // Assert
        assertEquals(0.0, normalPrice);
        assertEquals(0.0, studentPrice);
        assertEquals(0.0, vipPrice);
    }

    @Test
    @DisplayName("Negatif fiyat değeri işlenmesi")
    void testAllStrategies_NegativePrice() {
        // Act & Assert - Negative values should be handled gracefully
        double normalPrice = normalPriceStrategy.calculatePrice(-50.0);
        double studentPrice = studentPriceStrategy.calculatePrice(-50.0);
        double vipPrice = vipPriceStrategy.calculatePrice(-50.0);

        assertEquals(-50.0, normalPrice);
        assertEquals(-25.0, studentPrice);
        assertEquals(-75.0, vipPrice);
    }

    @Test
    @DisplayName("Büyük fiyat değeri hesaplaması")
    void testAllStrategies_LargePrice() {
        // Act
        double normalPrice = normalPriceStrategy.calculatePrice(10000.0);
        double studentPrice = studentPriceStrategy.calculatePrice(10000.0);
        double vipPrice = vipPriceStrategy.calculatePrice(10000.0);

        // Assert
        assertEquals(10000.0, normalPrice);
        assertEquals(5000.0, studentPrice);
        assertEquals(15000.0, vipPrice);
    }
}

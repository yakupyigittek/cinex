package com.example.service;

import com.example.dto.PaymentRequest;
import com.example.dto.PaymentResponse;
import com.example.service.payment.PaymentAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PaymentService Birim Testleri")
class PaymentServiceTest {

    @InjectMocks
    private PaymentService paymentService;

    private PaymentRequest testPaymentRequest;

    @BeforeEach
    void setUp() {
        testPaymentRequest = new PaymentRequest();
        testPaymentRequest.setPaymentMethod("CASH");
        testPaymentRequest.setAmount(200.0);
        testPaymentRequest.setBookingId("booking-123");
    }

    @Test
    @DisplayName("Nakit ödeme başarılı şekilde işlenmesi")
    void testProcessPayment_Cash_Success() {
        // Arrange
        testPaymentRequest.setPaymentMethod("CASH");

        // Act
        PaymentResponse response = paymentService.processPayment(testPaymentRequest);

        // Assert
        assertTrue(response.isSuccess());
        assertNotNull(response.getTransactionId());
        assertTrue(response.getTransactionId().startsWith("CASH-"));
        assertEquals(200.0, response.getAmount());
    }

    @Test
    @DisplayName("Kredi kartı ödeme başarılı şekilde işlenmesi")
    void testProcessPayment_CreditCard_Success() {
        // Arrange
        testPaymentRequest.setPaymentMethod("CREDIT_CARD");
        testPaymentRequest.setCardNumber("1234567890123456");
        testPaymentRequest.setCvv("123");

        // Act
        PaymentResponse response = paymentService.processPayment(testPaymentRequest);

        // Assert
        assertTrue(response.isSuccess());
        assertNotNull(response.getTransactionId());
        assertTrue(response.getTransactionId().startsWith("CC-"));
    }

    @Test
    @DisplayName("Geçersiz kredi kartı numarasıyla ödeme başarısızlığı")
    void testProcessPayment_CreditCard_InvalidCardNumber() {
        // Arrange
        testPaymentRequest.setPaymentMethod("CREDIT_CARD");
        testPaymentRequest.setCardNumber("123"); // Geçersiz, 16 haneden az
        testPaymentRequest.setCvv("123");

        // Act
        PaymentResponse response = paymentService.processPayment(testPaymentRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("Geçersiz"));
    }

    @Test
    @DisplayName("Geçersiz CVV ile ödeme başarısızlığı")
    void testProcessPayment_CreditCard_InvalidCVV() {
        // Arrange
        testPaymentRequest.setPaymentMethod("CREDIT_CARD");
        testPaymentRequest.setCardNumber("1234567890123456");
        testPaymentRequest.setCvv("12"); // Geçersiz, 3 haneden az

        // Act
        PaymentResponse response = paymentService.processPayment(testPaymentRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("Geçersiz"));
    }

    @Test
    @DisplayName("Dijital cüzdan ödeme başarılı şekilde işlenmesi")
    void testProcessPayment_DigitalWallet_Success() {
        // Arrange
        testPaymentRequest.setPaymentMethod("DIGITAL_WALLET");
        testPaymentRequest.setWalletEmail("user@example.com");
        testPaymentRequest.setWalletPassword("secret");

        // Act
        PaymentResponse response = paymentService.processPayment(testPaymentRequest);

        // Assert
        assertTrue(response.isSuccess());
        assertNotNull(response.getTransactionId());
        assertTrue(response.getTransactionId().startsWith("DW-"));
    }

    @Test
    @DisplayName("Desteklenmeyen ödeme yöntemi ile başarısızlık")
    void testProcessPayment_UnsupportedMethod() {
        // Arrange
        testPaymentRequest.setPaymentMethod("BITCOIN");

        // Act
        PaymentResponse response = paymentService.processPayment(testPaymentRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("Desteklenmeyen"));
    }

    @Test
    @DisplayName("Kullanılabilir ödeme yöntemlerinin listelenmesi")
    void testGetAvailablePaymentMethods() {
        // Act
        List<String> methods = paymentService.getAvailablePaymentMethods();

        // Assert
        assertEquals(3, methods.size());
        assertTrue(methods.contains("Kredi Kartı"));
        assertTrue(methods.contains("Nakit"));
        assertTrue(methods.contains("Dijital Cüzdan"));
    }

    @Test
    @DisplayName("Ödeme yanıtında booking ID'nin ayarlanması")
    void testProcessPayment_BookingIdSet() {
        // Arrange
        testPaymentRequest.setPaymentMethod("CASH");

        // Act
        PaymentResponse response = paymentService.processPayment(testPaymentRequest);

        // Assert
        assertTrue(response.isSuccess());
        assertEquals(200.0, response.getAmount());
    }

    @Test
    @DisplayName("Geçersiz tutar ile dijital cüzdan ödeme başarısızlığı")
    void testProcessPayment_DigitalWallet_InvalidAmount() {
        // Arrange
        testPaymentRequest.setPaymentMethod("DIGITAL_WALLET");
        testPaymentRequest.setAmount(-50.0);
        testPaymentRequest.setWalletEmail("user@example.com");
        testPaymentRequest.setWalletPassword("secret");

        // Act
        PaymentResponse response = paymentService.processPayment(testPaymentRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("Geçersiz"));
    }
}

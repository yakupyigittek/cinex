package com.example.service.payment;

import com.example.dto.PaymentRequest;
import com.example.dto.PaymentResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DigitalWalletAdapter Testleri")
class DigitalWalletAdapterTest {

    private DigitalWalletAdapter digitalWalletAdapter;
    private PaymentRequest testRequest;

    @BeforeEach
    void setUp() {
        digitalWalletAdapter = new DigitalWalletAdapter();
        testRequest = new PaymentRequest();
        testRequest.setBookingId("booking-456");
        testRequest.setAmount(150.0);
        testRequest.setWalletEmail("user@example.com");
        testRequest.setWalletPassword("secure123");
    }

    @Test
    @DisplayName("Geçerli dijital cüzdan ile ödeme başarılı")
    void testProcessPayment_ValidWallet_Success() {
        // Act
        PaymentResponse response = digitalWalletAdapter.processPayment(testRequest);

        // Assert
        assertTrue(response.isSuccess());
        assertEquals("Dijital cüzdan ödeme başarıyla tamamlandı", response.getMessage());
        assertNotNull(response.getTransactionId());
        assertTrue(response.getTransactionId().startsWith("DW-"));
    }

    @Test
    @DisplayName("Geçersiz e-mail adresi")
    void testProcessPayment_InvalidEmail() {
        // Arrange
        testRequest.setWalletEmail("invalid-email");

        // Act
        PaymentResponse response = digitalWalletAdapter.processPayment(testRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertEquals("Geçersiz e-mail adresi", response.getMessage());
    }

    @Test
    @DisplayName("Null e-mail adresi")
    void testProcessPayment_NullEmail() {
        // Arrange
        testRequest.setWalletEmail(null);

        // Act
        PaymentResponse response = digitalWalletAdapter.processPayment(testRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertEquals("Geçersiz e-mail adresi", response.getMessage());
    }

    @Test
    @DisplayName("Yetersiz cüzdan bakiyesi")
    void testProcessPayment_InsufficientBalance() {
        // Arrange
        testRequest.setAmount(10000.0); // Çok yüksek miktar

        // Act
        PaymentResponse response = digitalWalletAdapter.processPayment(testRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertEquals("Yetersiz cüzdan bakiyesi", response.getMessage());
    }

    @Test
    @DisplayName("Ödeme yöntemi adı")
    void testGetPaymentMethodName() {
        // Act
        String methodName = digitalWalletAdapter.getPaymentMethodName();

        // Assert
        assertEquals("Dijital Cüzdan", methodName);
    }

    @Test
    @DisplayName("DIGITAL_WALLET yöntemi desteklenmesi")
    void testSupports_DIGITAL_WALLET() {
        // Act & Assert
        assertTrue(digitalWalletAdapter.supports("DIGITAL_WALLET"));
        assertTrue(digitalWalletAdapter.supports("digital_wallet")); // Case insensitive
    }

    @Test
    @DisplayName("Diğer yöntemlerin desteklenmemesi")
    void testSupports_OtherMethods() {
        // Act & Assert
        assertFalse(digitalWalletAdapter.supports("CASH"));
        assertFalse(digitalWalletAdapter.supports("CREDIT_CARD"));
    }

    @Test
    @DisplayName("Null şifre ile ödeme başarısız")
    void testProcessPayment_NullPassword() {
        // Arrange
        testRequest.setWalletPassword(null);

        // Act
        PaymentResponse response = digitalWalletAdapter.processPayment(testRequest);

        // Assert
        assertFalse(response.isSuccess());
    }
}

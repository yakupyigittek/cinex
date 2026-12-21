package com.example.service.payment;

import com.example.dto.PaymentRequest;
import com.example.dto.PaymentResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CreditCardAdapter Testleri")
class CreditCardAdapterTest {

    private CreditCardAdapter creditCardAdapter;
    private PaymentRequest testRequest;

    @BeforeEach
    void setUp() {
        creditCardAdapter = new CreditCardAdapter();
        testRequest = new PaymentRequest();
        testRequest.setBookingId("booking-123");
        testRequest.setAmount(200.0);
        testRequest.setCardNumber("1234567890123456");
        testRequest.setCvv("123");
    }

    @Test
    @DisplayName("Geçerli kredi kartı ile ödeme başarılı")
    void testProcessPayment_ValidCard_Success() {
        // Act
        PaymentResponse response = creditCardAdapter.processPayment(testRequest);

        // Assert
        assertTrue(response.isSuccess());
        assertEquals("Kredi kartı ile ödeme başarıyla tamamlandı", response.getMessage());
        assertNotNull(response.getTransactionId());
        assertTrue(response.getTransactionId().startsWith("CC-"));
    }

    @Test
    @DisplayName("Geçersiz kart numarası (null)")
    void testProcessPayment_NullCardNumber() {
        // Arrange
        testRequest.setCardNumber(null);

        // Act
        PaymentResponse response = creditCardAdapter.processPayment(testRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertEquals("Geçersiz kart numarası", response.getMessage());
    }

    @Test
    @DisplayName("Geçersiz kart numarası (16 haneden az)")
    void testProcessPayment_ShortCardNumber() {
        // Arrange
        testRequest.setCardNumber("123456");

        // Act
        PaymentResponse response = creditCardAdapter.processPayment(testRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertEquals("Geçersiz kart numarası", response.getMessage());
    }

    @Test
    @DisplayName("Geçersiz CVV (null)")
    void testProcessPayment_NullCVV() {
        // Arrange
        testRequest.setCvv(null);

        // Act
        PaymentResponse response = creditCardAdapter.processPayment(testRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertEquals("Geçersiz CVV", response.getMessage());
    }

    @Test
    @DisplayName("Geçersiz CVV (3 haneden farklı)")
    void testProcessPayment_InvalidCVVLength() {
        // Arrange
        testRequest.setCvv("12");

        // Act
        PaymentResponse response = creditCardAdapter.processPayment(testRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertEquals("Geçersiz CVV", response.getMessage());
    }

    @Test
    @DisplayName("Ödeme yöntemi adı")
    void testGetPaymentMethodName() {
        // Act
        String methodName = creditCardAdapter.getPaymentMethodName();

        // Assert
        assertEquals("Kredi Kartı", methodName);
    }

    @Test
    @DisplayName("CREDIT_CARD yöntemi desteklenmesi")
    void testSupports_CREDIT_CARD() {
        // Act & Assert
        assertTrue(creditCardAdapter.supports("CREDIT_CARD"));
        assertTrue(creditCardAdapter.supports("credit_card")); // Case insensitive
    }

    @Test
    @DisplayName("Diğer yöntemlerin desteklenmemesi")
    void testSupports_OtherMethods() {
        // Act & Assert
        assertFalse(creditCardAdapter.supports("CASH"));
        assertFalse(creditCardAdapter.supports("DIGITAL_WALLET"));
    }

    @Test
    @DisplayName("Exact 16 haneli kart numarası geçerli")
    void testProcessPayment_Exact16DigitCard() {
        // Arrange
        testRequest.setCardNumber("1111222233334444");

        // Act
        PaymentResponse response = creditCardAdapter.processPayment(testRequest);

        // Assert
        assertTrue(response.isSuccess());
    }
}

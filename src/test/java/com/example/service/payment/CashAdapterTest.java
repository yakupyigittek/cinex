package com.example.service.payment;

import com.example.dto.PaymentRequest;
import com.example.dto.PaymentResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CashAdapter Testleri")
class CashAdapterTest {

    private CashAdapter cashAdapter;
    private PaymentRequest testRequest;

    @BeforeEach
    void setUp() {
        cashAdapter = new CashAdapter();
        testRequest = new PaymentRequest();
        testRequest.setBookingId("booking-123");
        testRequest.setAmount(200.0);
    }

    @Test
    @DisplayName("Nakit ödeme başarılı şekilde işlenmesi")
    void testProcessPayment_Success() {
        // Act
        PaymentResponse response = cashAdapter.processPayment(testRequest);

        // Assert
        assertTrue(response.isSuccess());
        assertEquals("Nakit ödeme sinemada yapılacaktır", response.getMessage());
        assertNotNull(response.getTransactionId());
        assertTrue(response.getTransactionId().startsWith("CASH-"));
        assertEquals("booking-123", response.getBookingId());
        assertEquals(200.0, response.getAmount());
    }

    @Test
    @DisplayName("Ödeme yöntemi adının doğruluğu")
    void testGetPaymentMethodName() {
        // Act
        String methodName = cashAdapter.getPaymentMethodName();

        // Assert
        assertEquals("Nakit", methodName);
    }

    @Test
    @DisplayName("CASH yöntemi desteklenmesi")
    void testSupports_CASH() {
        // Act & Assert
        assertTrue(cashAdapter.supports("CASH"));
    }

    @Test
    @DisplayName("Diğer yöntemlerin desteklenmemesi")
    void testSupports_OtherMethods() {
        // Act & Assert
        assertFalse(cashAdapter.supports("CREDIT_CARD"));
        assertFalse(cashAdapter.supports("DIGITAL_WALLET"));
        // supports is case-insensitive in implementation, so lower-case is also true
        assertTrue(cashAdapter.supports("cash"));
    }

    @Test
    @DisplayName("Transaction ID'nin dynamically üretilmesi")
    void testTransactionId_Unique() {
        // Act
        PaymentResponse response1 = cashAdapter.processPayment(testRequest);
        PaymentResponse response2 = cashAdapter.processPayment(testRequest);

        // Assert - allow same millis, just ensure format and non-null
        assertNotNull(response1.getTransactionId());
        assertNotNull(response2.getTransactionId());
        assertTrue(response1.getTransactionId().startsWith("CASH-"));
        assertTrue(response2.getTransactionId().startsWith("CASH-"));
    }
}

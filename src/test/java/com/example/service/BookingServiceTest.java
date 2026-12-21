package com.example.service;

import com.example.dto.BookingSummaryRequest;
import com.example.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BookingService Birim Testleri")
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private BookingService bookingService;

    private BookingSummaryRequest testBooking;

    @BeforeEach
    void setUp() {
        testBooking = new BookingSummaryRequest();
        testBooking.setBookingId("test-booking-123");
        testBooking.setMovie("Test Film");
        testBooking.setMovieImage("test.png");
        testBooking.setDate("2025-01-23");
        testBooking.setTime("16:00");
        testBooking.setSeats(Arrays.asList("A1", "A2"));
        testBooking.setTotalPrice(200.0);
        testBooking.setPaymentMethod("CASH");
        testBooking.setTransactionId("TXN-123");
        testBooking.setStatus("CONFIRMED");
    }

    @Test
    @DisplayName("Booking başarılı oluşturulması")
    void testCreateBooking_Success() {
        // Arrange
        String expectedId = "booking-id-123";
        when(bookingRepository.saveBooking(any(BookingSummaryRequest.class)))
                .thenReturn(expectedId);

        // Act
        String bookingId = bookingService.createBooking(
                "Test Film",
                "test.png",
                "2025-01-23",
                "16:00",
                Arrays.asList("A1", "A2"),
                200.0,
                "CASH",
                "TXN-123"
        );

        // Assert
        assertEquals(expectedId, bookingId);
        verify(bookingRepository, times(1)).saveBooking(any(BookingSummaryRequest.class));
    }

    @Test
    @DisplayName("Booking ID ile başarılı şekilde getirilmesi")
    void testGetBookingById_Success() {
        // Arrange
        when(bookingRepository.findById("test-booking-123"))
                .thenReturn(Optional.of(testBooking));

        // Act
        Optional<BookingSummaryRequest> result = bookingService.getBookingById("test-booking-123");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("Test Film", result.get().getMovie());
        assertEquals("test-booking-123", result.get().getBookingId());
        verify(bookingRepository, times(1)).findById("test-booking-123");
    }

    @Test
    @DisplayName("Booking ID ile bulunamazsa empty Optional dönmesi")
    void testGetBookingById_NotFound() {
        // Arrange
        when(bookingRepository.findById("non-existent-id"))
                .thenReturn(Optional.empty());

        // Act
        Optional<BookingSummaryRequest> result = bookingService.getBookingById("non-existent-id");

        // Assert
        assertTrue(result.isEmpty());
        verify(bookingRepository, times(1)).findById("non-existent-id");
    }

    @Test
    @DisplayName("Tüm bookings'lerin başarılı şekilde getirilmesi")
    void testGetAllBookings_Success() {
        // Arrange
        BookingSummaryRequest booking2 = new BookingSummaryRequest();
        booking2.setBookingId("booking-2");
        booking2.setMovie("Film 2");

        List<BookingSummaryRequest> bookings = Arrays.asList(testBooking, booking2);
        when(bookingRepository.findAll()).thenReturn(bookings);

        // Act
        List<BookingSummaryRequest> result = bookingService.getAllBookings();

        // Assert
        assertEquals(2, result.size());
        assertEquals("Test Film", result.get(0).getMovie());
        assertEquals("Film 2", result.get(1).getMovie());
        verify(bookingRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Boş booking listesi dönmesi")
    void testGetAllBookings_Empty() {
        // Arrange
        when(bookingRepository.findAll()).thenReturn(Arrays.asList());

        // Act
        List<BookingSummaryRequest> result = bookingService.getAllBookings();

        // Assert
        assertTrue(result.isEmpty());
        verify(bookingRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Film ismine göre booking'lerin getirilmesi")
    void testGetBookingsByMovie_Success() {
        // Arrange
        List<BookingSummaryRequest> filmBookings = Arrays.asList(testBooking);
        when(bookingRepository.findByMovie("Test Film"))
                .thenReturn(filmBookings);

        // Act
        List<BookingSummaryRequest> result = bookingService.getBookingsByMovie("Test Film");

        // Assert
        assertEquals(1, result.size());
        assertEquals("Test Film", result.get(0).getMovie());
        verify(bookingRepository, times(1)).findByMovie("Test Film");
    }

    @Test
    @DisplayName("Booking'in başarılı şekilde güncellenmesi")
    void testUpdateBooking_Success() {
        // Arrange
        testBooking.setStatus("CANCELLED");
        when(bookingRepository.saveBooking(testBooking))
                .thenReturn(testBooking.getBookingId());

        // Act
        bookingService.updateBooking(testBooking);

        // Assert
        verify(bookingRepository, times(1)).saveBooking(testBooking);
    }

    @Test
    @DisplayName("Booking'in başarılı şekilde iptal edilmesi")
    void testCancelBooking_Success() {
        // Arrange
        when(bookingRepository.findById("test-booking-123")).thenReturn(Optional.of(testBooking));
        when(bookingRepository.cancelBooking("test-booking-123")).thenReturn(true);

        // Act
        boolean result = bookingService.cancelBooking("test-booking-123");

        // Assert
        assertTrue(result);
        verify(bookingRepository, times(1)).cancelBooking("test-booking-123");
    }

    @Test
    @DisplayName("Var olmayan booking'in iptal edilememesi")
    void testCancelBooking_NotFound() {
        // Arrange
        when(bookingRepository.findById("non-existent-id")).thenReturn(Optional.empty());

        // Act
        boolean result = bookingService.cancelBooking("non-existent-id");

        // Assert
        assertFalse(result);
        verify(bookingRepository, never()).cancelBooking("non-existent-id");
    }
}

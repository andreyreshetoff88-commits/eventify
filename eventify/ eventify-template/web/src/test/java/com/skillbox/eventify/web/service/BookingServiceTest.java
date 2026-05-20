package com.skillbox.eventify.web.service;

import com.skillbox.eventify.domain.entity.Booking;
import com.skillbox.eventify.domain.entity.Event;
import com.skillbox.eventify.domain.entity.Status;
import com.skillbox.eventify.domain.entity.User;
import com.skillbox.eventify.domain.exception.BookingNotFoundException;
import com.skillbox.eventify.domain.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {
    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private User testUser;
    private User otherUser;
    private Event testEvent;
    private Booking testBooking;
    private UUID testId;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();

        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setEmail("user@example.com");
        testUser.setFirstName("Test");
        testUser.setLastName("User");

        otherUser = new User();
        otherUser.setId(UUID.randomUUID());
        otherUser.setEmail("other@example.com");

        testEvent = new Event();
        testEvent.setId(UUID.randomUUID());
        testEvent.setTitle("Test Event");
        testEvent.setTotalTickets(100);
        testEvent.setDateTime(LocalDateTime.now().plusDays(7));

        testBooking = new Booking();
        testBooking.setId(testId);
        testBooking.setUser(testUser);
        testBooking.setEvent(testEvent);
        testBooking.setTicketCount(2);
        testBooking.setStatus(Status.PENDING);
        testBooking.setCreatedAt(LocalDateTime.now());
        testBooking.setExpiryTime(LocalDateTime.now().plusMinutes(15));
    }

    @Test
    @DisplayName("Should create booking with PENDING status and 15 min expiry time")
    void createBooking_ShouldSetPendingStatusAndExpiryTime() {
        // Given
        Booking newBooking = new Booking();
        newBooking.setEvent(testEvent);
        newBooking.setTicketCount(2);

        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking saved = invocation.getArgument(0);
            saved.setId(testId);
            return saved;
        });

        // When
        Booking result = bookingService.createBooking(testUser, newBooking);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(testId);
        assertThat(result.getUser()).isEqualTo(testUser);
        assertThat(result.getEvent()).isEqualTo(testEvent);
        assertThat(result.getTicketCount()).isEqualTo(2);
        assertThat(result.getStatus()).isEqualTo(Status.PENDING);
        assertThat(result.getExpiryTime()).isNotNull();
        assertThat(result.getExpiryTime())
                .isBetween(LocalDateTime.now().plusMinutes(14), LocalDateTime.now().plusMinutes(16));

        verify(bookingRepository, times(1)).save(any(Booking.class));
    }

    @Test
    @DisplayName("Should create booking with ticket count = 1")
    void createBooking_WithSingleTicket_ShouldSucceed() {
        // Given
        Booking newBooking = new Booking();
        newBooking.setEvent(testEvent);
        newBooking.setTicketCount(1);

        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking saved = inv.getArgument(0);
            saved.setId(testId);
            return saved;
        });

        // When
        Booking result = bookingService.createBooking(testUser, newBooking);

        // Then
        assertThat(result.getTicketCount()).isEqualTo(1);
        assertThat(result.getStatus()).isEqualTo(Status.PENDING);
    }

    @Test
    @DisplayName("Should create booking with maximum ticket count")
    void createBooking_WithMaxTickets_ShouldSucceed() {
        // Given
        int maxTickets = testEvent.getTotalTickets();
        Booking newBooking = new Booking();
        newBooking.setEvent(testEvent);
        newBooking.setTicketCount(maxTickets);

        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking saved = inv.getArgument(0);
            saved.setId(testId);
            return saved;
        });

        // When
        Booking result = bookingService.createBooking(testUser, newBooking);

        // Then
        assertThat(result.getTicketCount()).isEqualTo(maxTickets);
    }

    @Test
    @DisplayName("Should create booking with different users for same event")
    void createBooking_DifferentUsersForSameEvent_ShouldSucceed() {
        // Given
        Booking user1Booking = new Booking();
        user1Booking.setEvent(testEvent);
        user1Booking.setTicketCount(1);

        Booking user2Booking = new Booking();
        user2Booking.setEvent(testEvent);
        user2Booking.setTicketCount(3);

        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        Booking result1 = bookingService.createBooking(testUser, user1Booking);
        Booking result2 = bookingService.createBooking(otherUser, user2Booking);

        // Then
        assertThat(result1.getUser()).isEqualTo(testUser);
        assertThat(result1.getTicketCount()).isEqualTo(1);
        assertThat(result2.getUser()).isEqualTo(otherUser);
        assertThat(result2.getTicketCount()).isEqualTo(3);

        verify(bookingRepository, times(2)).save(any(Booking.class));
    }

    @Test
    @DisplayName("Should return booking when ID exists")
    void getBooking_WhenExists_ShouldReturnBooking() {
        // Given
        when(bookingRepository.findById(testId)).thenReturn(Optional.of(testBooking));

        // When
        Booking result = bookingService.getBooking(testId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(testId);
        assertThat(result.getUser().getEmail()).isEqualTo("user@example.com");
        assertThat(result.getEvent().getTitle()).isEqualTo("Test Event");
        assertThat(result.getTicketCount()).isEqualTo(2);
        assertThat(result.getStatus()).isEqualTo(Status.PENDING);

        verify(bookingRepository).findById(testId);
    }

    @Test
    @DisplayName("Should throw BookingNotFoundException when ID does not exist")
    void getBooking_WhenNotFound_ShouldThrowException() {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        when(bookingRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> bookingService.getBooking(nonExistentId))
                .isInstanceOf(BookingNotFoundException.class)
                .hasMessage("Booking with id " + nonExistentId + " not found");

        verify(bookingRepository).findById(nonExistentId);
    }

    @Test
    @DisplayName("Should return booking with CONFIRMED status when exists")
    void getBooking_WithConfirmedStatus_ShouldReturnBooking() {
        // Given
        testBooking.setStatus(Status.CONFIRMED);
        testBooking.setConfirmedAt(LocalDateTime.now());

        when(bookingRepository.findById(testId)).thenReturn(Optional.of(testBooking));

        // When
        Booking result = bookingService.getBooking(testId);

        // Then
        assertThat(result.getStatus()).isEqualTo(Status.CONFIRMED);
        assertThat(result.getConfirmedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should return booking with CANCELLED status when exists")
    void getBooking_WithCancelledStatus_ShouldReturnBooking() {
        // Given
        testBooking.setStatus(Status.CANCELLED);
        when(bookingRepository.findById(testId)).thenReturn(Optional.of(testBooking));

        // When
        Booking result = bookingService.getBooking(testId);

        // Then
        assertThat(result.getStatus()).isEqualTo(Status.CANCELLED);
    }

    @Test
    @DisplayName("Should return booking with EXPIRED status when exists")
    void getBooking_WithExpiredStatus_ShouldReturnBooking() {
        // Given
        testBooking.setStatus(Status.EXPIRED);
        testBooking.setExpiryTime(LocalDateTime.now().minusMinutes(5));
        when(bookingRepository.findById(testId)).thenReturn(Optional.of(testBooking));

        // When
        Booking result = bookingService.getBooking(testId);

        // Then
        assertThat(result.getStatus()).isEqualTo(Status.EXPIRED);
        assertThat(result.getExpiryTime()).isBefore(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should cancel PENDING booking - change status to CANCELLED")
    void cancelBooking_WhenPending_ShouldSetCancelledStatus() {
        // Given
        testBooking.setStatus(Status.PENDING);
        when(bookingRepository.findById(testId)).thenReturn(Optional.of(testBooking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(testBooking);

        // When
        bookingService.cancelBooking(testId);

        // Then
        assertThat(testBooking.getStatus()).isEqualTo(Status.CANCELLED);
        verify(bookingRepository).save(testBooking);
    }

    @Test
    @DisplayName("Should NOT cancel CONFIRMED booking - throws exception")
    void cancelBooking_WhenConfirmed_ShouldThrowException() {
        // Given
        testBooking.setStatus(Status.CONFIRMED);
        when(bookingRepository.findById(testId)).thenReturn(Optional.of(testBooking));

        // When & Then
        assertThatThrownBy(() -> bookingService.cancelBooking(testId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot cancel booking with status " + Status.CONFIRMED);

        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should NOT cancel EXPIRED booking - throws exception")
    void cancelBooking_WhenExpired_ShouldThrowException() {
        // Given
        testBooking.setStatus(Status.EXPIRED);
        when(bookingRepository.findById(testId)).thenReturn(Optional.of(testBooking));

        // When & Then
        assertThatThrownBy(() -> bookingService.cancelBooking(testId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot cancel booking with status " + Status.EXPIRED);

        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw BookingNotFoundException when booking not found")
    void cancelBooking_WhenNotFound_ShouldThrowException() {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        when(bookingRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> bookingService.cancelBooking(nonExistentId))
                .isInstanceOf(BookingNotFoundException.class);
    }

    @Test
    @DisplayName("Should confirm PENDING booking - set CONFIRMED and confirmedAt")
    void confirmBooking_WhenPending_ShouldSetConfirmedStatus() {
        // Given
        testBooking.setStatus(Status.PENDING);
        when(bookingRepository.findById(testId)).thenReturn(Optional.of(testBooking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(testBooking);

        // When
        Booking result = bookingService.confirmBooking(testId);

        // Then
        assertThat(result.getStatus()).isEqualTo(Status.CONFIRMED);
        assertThat(result.getConfirmedAt()).isNotNull();
        assertThat(result.getConfirmedAt()).isBetween(LocalDateTime.now().minusSeconds(1), LocalDateTime.now().plusSeconds(1));

        verify(bookingRepository).save(testBooking);
    }

    @Test
    @DisplayName("Should NOT confirm already CONFIRMED booking - throws exception")
    void confirmBooking_WhenAlreadyConfirmed_ShouldThrowException() {
        // Given
        testBooking.setStatus(Status.CONFIRMED);
        when(bookingRepository.findById(testId)).thenReturn(Optional.of(testBooking));

        // When & Then
        assertThatThrownBy(() -> bookingService.confirmBooking(testId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot confirm booking with status " + Status.CONFIRMED);

        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should NOT confirm CANCELLED booking - throws exception")
    void confirmBooking_WhenCancelled_ShouldThrowException() {
        // Given
        testBooking.setStatus(Status.CANCELLED);
        when(bookingRepository.findById(testId)).thenReturn(Optional.of(testBooking));

        // When & Then
        assertThatThrownBy(() -> bookingService.confirmBooking(testId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot confirm booking with status " + Status.CANCELLED);
    }

    @Test
    @DisplayName("Should NOT confirm EXPIRED booking - throws exception")
    void confirmBooking_WhenExpired_ShouldThrowException() {
        // Given
        testBooking.setStatus(Status.EXPIRED);
        when(bookingRepository.findById(testId)).thenReturn(Optional.of(testBooking));

        // When & Then
        assertThatThrownBy(() -> bookingService.confirmBooking(testId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot confirm booking with status " + Status.EXPIRED);
    }

    @Test
    @DisplayName("Should throw BookingNotFoundException when booking not found")
    void confirmBooking_WhenNotFound_ShouldThrowException() {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        when(bookingRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> bookingService.confirmBooking(nonExistentId))
                .isInstanceOf(BookingNotFoundException.class);
    }
}
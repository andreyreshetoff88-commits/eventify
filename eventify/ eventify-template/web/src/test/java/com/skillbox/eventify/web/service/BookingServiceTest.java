package com.skillbox.eventify.web.service;

import com.skillbox.eventify.domain.entity.Booking;
import com.skillbox.eventify.domain.entity.Event;
import com.skillbox.eventify.domain.entity.User;
import com.skillbox.eventify.domain.exception.BookingNotFoundException;
import com.skillbox.eventify.domain.model.Page;
import com.skillbox.eventify.domain.model.PageRequest;
import com.skillbox.eventify.domain.model.SortDirection;
import com.skillbox.eventify.domain.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BookingService Unit Tests")
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private User testUser;
    private User otherUser;
    private Event testEvent;
    private Booking testBooking;
    private Long testId;

    @BeforeEach
    void setUp() {
        testId = 1L;

        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("user@example.com");

        otherUser = new User();
        otherUser.setId(2L);
        otherUser.setEmail("other@example.com");

        testEvent = new Event();
        testEvent.setId(1L);
        testEvent.setTitle("Test Event");
        testEvent.setTotalTickets(100);
        testEvent.setDateTime(LocalDateTime.now().plusDays(7));

        testBooking = new Booking();
        testBooking.setId(testId);
        testBooking.setUser(testUser);
        testBooking.setEvent(testEvent);
        testBooking.setTicketCount(2);
        testBooking.setConfirmed(false);
        testBooking.setTimezone("UTC");
        testBooking.setCreatedAt(LocalDateTime.now());
        testBooking.setExpiryTime(LocalDateTime.now().plusMinutes(15));
    }

    @Test
    @DisplayName("Should create booking with confirmed=false and 15 min expiry time")
    void createBooking_ShouldSetConfirmedFalseAndExpiryTime() {
        Booking newBooking = new Booking();
        newBooking.setEvent(testEvent);
        newBooking.setTicketCount(2);

        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking saved = invocation.getArgument(0);
            saved.setId(testId);
            return saved;
        });

        Booking result = bookingService.createBooking(testUser, newBooking);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(testId);
        assertThat(result.getUser()).isEqualTo(testUser);
        assertThat(result.getEvent()).isEqualTo(testEvent);
        assertThat(result.getTicketCount()).isEqualTo(2);
        assertThat(result.isConfirmed()).isFalse();
        assertThat(result.getExpiryTime()).isNotNull();
        assertThat(result.getExpiryTime())
                .isBetween(LocalDateTime.now().plusMinutes(14), LocalDateTime.now().plusMinutes(16));

        verify(bookingRepository, times(1)).save(any(Booking.class));
    }

    @Test
    @DisplayName("Should return booking when ID exists")
    void getBooking_WhenExists_ShouldReturnBooking() {
        when(bookingRepository.findById(testId)).thenReturn(Optional.of(testBooking));

        Booking result = bookingService.getBooking(testId);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(testId);
        assertThat(result.getUser().getEmail()).isEqualTo("user@example.com");
        assertThat(result.getEvent().getTitle()).isEqualTo("Test Event");
        assertThat(result.getTicketCount()).isEqualTo(2);
        assertThat(result.isConfirmed()).isFalse();

        verify(bookingRepository).findById(testId);
    }

    @Test
    @DisplayName("Should throw BookingNotFoundException when ID does not exist")
    void getBooking_WhenNotFound_ShouldThrowException() {
        Long nonExistentId = 999L;
        when(bookingRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.getBooking(nonExistentId))
                .isInstanceOf(BookingNotFoundException.class)
                .hasMessage("Booking with id " + nonExistentId + " not found");

        verify(bookingRepository).findById(nonExistentId);
    }

    @Test
    @DisplayName("Should cancel PENDING booking - delete it")
    void cancelBooking_WhenNotConfirmed_ShouldDelete() {
        testBooking.setConfirmed(false);
        when(bookingRepository.findById(testId)).thenReturn(Optional.of(testBooking));
        doNothing().when(bookingRepository).delete(testBooking);

        bookingService.cancelBooking(testId);

        verify(bookingRepository).delete(testBooking);
    }

    @Test
    @DisplayName("Should NOT cancel CONFIRMED booking - throws exception")
    void cancelBooking_WhenConfirmed_ShouldThrowException() {
        testBooking.setConfirmed(true);
        when(bookingRepository.findById(testId)).thenReturn(Optional.of(testBooking));

        assertThatThrownBy(() -> bookingService.cancelBooking(testId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot cancel confirmed booking");

        verify(bookingRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Should confirm PENDING booking - set confirmed=true and confirmedAt")
    void confirmBooking_WhenNotConfirmed_ShouldSetConfirmedStatus() {
        testBooking.setConfirmed(false);
        when(bookingRepository.findById(testId)).thenReturn(Optional.of(testBooking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(testBooking);

        Booking result = bookingService.confirmBooking(testId);

        assertThat(result.isConfirmed()).isTrue();
        assertThat(result.getConfirmedAt()).isNotNull();

        verify(bookingRepository).save(testBooking);
    }

    @Test
    @DisplayName("Should NOT confirm already confirmed booking - throws exception")
    void confirmBooking_WhenAlreadyConfirmed_ShouldThrowException() {
        testBooking.setConfirmed(true);
        when(bookingRepository.findById(testId)).thenReturn(Optional.of(testBooking));

        assertThatThrownBy(() -> bookingService.confirmBooking(testId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Booking already confirmed");

        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should update ticket count")
    void updateBooking_ShouldUpdateTicketCount() {
        Booking updatedData = new Booking();
        updatedData.setTicketCount(5);

        when(bookingRepository.findById(testId)).thenReturn(Optional.of(testBooking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(testBooking);

        Booking result = bookingService.updateBooking(testId, updatedData);

        assertThat(result.getTicketCount()).isEqualTo(5);
    }

    @Test
    @DisplayName("Should return user bookings page")
    void getUserBookings_ShouldReturnPage() {
        PageRequest pageRequest = new PageRequest(0, 10, "createdAt", SortDirection.DESC);
        Page<Booking> expectedPage = new Page<>(List.of(testBooking), 0, 10, 1);

        when(bookingRepository.findByUser(testUser, pageRequest)).thenReturn(expectedPage);

        Page<Booking> result = bookingService.getUserBookings(testUser, pageRequest);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        verify(bookingRepository).findByUser(testUser, pageRequest);
    }

    @Test
    @DisplayName("Should delete booking directly")
    void deleteBooking_ShouldDelete() {
        when(bookingRepository.findById(testId)).thenReturn(Optional.of(testBooking));
        doNothing().when(bookingRepository).delete(testBooking);

        bookingService.deleteBooking(testId);

        verify(bookingRepository).delete(testBooking);
    }
}
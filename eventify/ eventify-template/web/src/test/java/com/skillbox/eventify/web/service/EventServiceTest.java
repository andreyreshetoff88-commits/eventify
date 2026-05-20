package com.skillbox.eventify.web.service;

import com.skillbox.eventify.domain.entity.Event;
import com.skillbox.eventify.domain.exception.EventNotFoundException;
import com.skillbox.eventify.domain.repository.BookingRepository;
import com.skillbox.eventify.domain.repository.EventRepository;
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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EventService Unit Tests")
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private EventServiceImpl eventService;

    private Event testEvent;
    private UUID testId;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        testEvent = new Event();
        testEvent.setId(testId);
        testEvent.setTitle("Test Event");
        testEvent.setDescription("Test Description");
        testEvent.setDateTime(LocalDateTime.now().plusDays(7));
        testEvent.setTotalTickets(100);
        testEvent.setCoverUrl("https://example.com/cover.jpg");
    }

    @Test
    @DisplayName("Should create and return event")
    void createEvent_ShouldSaveAndReturnEvent() {
        when(eventRepository.save(testEvent)).thenReturn(testEvent);

        Event result = eventService.createEvent(testEvent);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(testId);
        assertThat(result.getTitle()).isEqualTo("Test Event");
        verify(eventRepository).save(testEvent);
    }

    @Test
    @DisplayName("Should return event when exists")
    void getEvent_WhenExists_ShouldReturnEvent() {
        when(eventRepository.findById(testId)).thenReturn(Optional.of(testEvent));

        Event result = eventService.getEvent(testId);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(testId);
        verify(eventRepository).findById(testId);
    }

    @Test
    @DisplayName("Should throw exception when event not found")
    void getEvent_WhenNotFound_ShouldThrowException() {
        UUID fakeId = UUID.randomUUID();
        when(eventRepository.findById(fakeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> eventService.getEvent(fakeId))
                .isInstanceOf(EventNotFoundException.class)
                .hasMessageContaining(fakeId.toString());
    }

    @Test
    @DisplayName("Should update only provided fields")
    void updateEvent_ShouldUpdateFields() {
        Event updateData = new Event();
        updateData.setTitle("New Title");
        updateData.setTotalTickets(150);
        updateData.setDescription("");
        updateData.setCoverUrl("");
        updateData.setDateTime(null);

        when(eventRepository.findById(testId)).thenReturn(Optional.of(testEvent));
        when(eventRepository.save(any(Event.class))).thenReturn(testEvent);

        Event result = eventService.updateEvent(testId, updateData);

        assertThat(result.getTitle()).isEqualTo("New Title");
        assertThat(result.getTotalTickets()).isEqualTo(150);
        assertThat(result.getDescription()).isEqualTo("Test Description");
    }

    @Test
    @DisplayName("Should delete existing event")
    void deleteEvent_ShouldDelete() {
        when(eventRepository.findById(testId)).thenReturn(Optional.of(testEvent));
        doNothing().when(eventRepository).delete(testEvent);

        eventService.deleteEvent(testId);

        verify(eventRepository).delete(testEvent);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent event")
    void deleteEvent_WhenNotFound_ShouldThrowException() {
        UUID fakeId = UUID.randomUUID();
        when(eventRepository.findById(fakeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> eventService.deleteEvent(fakeId))
                .isInstanceOf(EventNotFoundException.class);
    }

    @Test
    @DisplayName("Should return list of all events")
    void getAllEvents_ShouldReturnList() {
        when(eventRepository.findAll()).thenReturn(List.of(testEvent));

        List<Event> result = eventService.getAllEvents();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(testId);
    }

    @Test
    @DisplayName("Should return empty list when no events")
    void getAllEvents_WhenNoEvents_ShouldReturnEmptyList() {
        when(eventRepository.findAll()).thenReturn(List.of());

        List<Event> result = eventService.getAllEvents();

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should calculate available tickets (total - confirmed)")
    void calculateAvailableTickets_ShouldReturnDifference() {
        when(bookingRepository.sumConfirmedTicketCountByEvent(testEvent)).thenReturn(30);

        int result = eventService.calculateAvailableTickets(testEvent);

        assertThat(result).isEqualTo(70);
    }

    @Test
    @DisplayName("Should return total tickets when no confirmed bookings")
    void calculateAvailableTickets_WhenNoBookings_ShouldReturnTotal() {
        when(bookingRepository.sumConfirmedTicketCountByEvent(testEvent)).thenReturn(null);

        int result = eventService.calculateAvailableTickets(testEvent);

        assertThat(result).isEqualTo(100);
    }
}
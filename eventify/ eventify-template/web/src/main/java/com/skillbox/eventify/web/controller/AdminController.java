package com.skillbox.eventify.web.controller;

import com.skillbox.eventify.domain.entity.Booking;
import com.skillbox.eventify.domain.entity.Event;
import com.skillbox.eventify.domain.model.Page;
import com.skillbox.eventify.domain.model.PageRequest;
import com.skillbox.eventify.domain.model.SortDirection;
import com.skillbox.eventify.domain.service.BookingService;
import com.skillbox.eventify.domain.service.EventService;
import com.skillbox.eventify.web.dto.requests.CreateEventRequest;
import com.skillbox.eventify.web.dto.requests.UpdateEventRequest;
import com.skillbox.eventify.web.dto.response.BookingResponse;
import com.skillbox.eventify.web.dto.response.EventResponse;
import com.skillbox.eventify.web.mapper.BookingMapper;
import com.skillbox.eventify.web.mapper.EventMapper;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Hidden
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final EventService eventService;
    private final BookingService bookingService;

    @PostMapping("/events")
    public ResponseEntity<EventResponse> createEvent(@Valid @RequestBody CreateEventRequest request) {
        Event event = EventMapper.toEntity(request);
        Event createdEvent = eventService.createEvent(event);
        EventResponse eventResponse = EventMapper.toResponse(createdEvent, eventService.calculateAvailableTickets(event));
        return ResponseEntity.status(HttpStatus.CREATED).body(eventResponse);
    }

    @PutMapping("/events/{id}")
    public ResponseEntity<EventResponse> updateEvent(@PathVariable Long id,
                                                     @Valid @RequestBody UpdateEventRequest request) {
        Event event = EventMapper.toEntity(request);
        Event updatedEvent = eventService.updateEvent(id, event);
        EventResponse eventResponse = EventMapper.toResponse(updatedEvent, eventService.calculateAvailableTickets(event));
        return ResponseEntity.ok(eventResponse);
    }

    @DeleteMapping("/events/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/bookings")
    public ResponseEntity<Page<BookingResponse>> getAllBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") SortDirection direction,
            @RequestParam(required = false) Long eventId,
            @RequestParam(defaultValue = "false") boolean unconfirmedOnly
    ) {
        PageRequest pageRequest = new PageRequest(page, size, sortBy, direction);
        Page<Booking> bookingPage = bookingService.getAllBookings(pageRequest, eventId, unconfirmedOnly);

        Page<BookingResponse> responsePage = new Page<>(
                bookingPage.getContent().stream()
                        .map(booking -> BookingMapper.toResponse(
                                booking, eventService.calculateAvailableTickets(booking.getEvent())
                        )).toList(),
                bookingPage.getPage(),
                bookingPage.getSize(),
                bookingPage.getTotalElements()
        );

        return ResponseEntity.ok(responsePage);
    }

    @PutMapping("/bookings/{id}/confirm")
    public ResponseEntity<BookingResponse> confirmBooking(@PathVariable Long id) {
        Booking booking = bookingService.confirmBooking(id);
        BookingResponse response = BookingMapper.toResponse(
                booking,
                eventService.calculateAvailableTickets(booking.getEvent())
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/bookings/{id}")
    public ResponseEntity<Void> deleteBooking(@PathVariable Long id) {
        bookingService.deleteBooking(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/events")
    public ResponseEntity<List<EventResponse>> getAllEvents() {
        List<Event> events = eventService.getAllEvents();
        List<EventResponse> responses = events.stream()
                .map(event -> EventMapper.toResponse(event, eventService.calculateAvailableTickets(event)))
                .toList();
        return ResponseEntity.ok(responses);
    }
}
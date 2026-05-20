package com.skillbox.eventify.domain.service;

import com.skillbox.eventify.domain.entity.Event;
import com.skillbox.eventify.domain.model.Page;
import com.skillbox.eventify.domain.model.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface EventService {
    Event createEvent(Event event);

    Event updateEvent(UUID id, Event event);

    void deleteEvent(UUID id);

    Event getEvent(UUID id);

    List<Event> getAllEvents();

    int calculateAvailableTickets(Event event);

    Page<Event> getEvents(PageRequest pageRequest, LocalDateTime from, LocalDateTime to);
}

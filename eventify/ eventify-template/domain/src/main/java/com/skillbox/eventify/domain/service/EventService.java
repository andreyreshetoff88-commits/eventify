package com.skillbox.eventify.domain.service;

import com.skillbox.eventify.domain.entity.Event;
import com.skillbox.eventify.domain.model.Page;
import com.skillbox.eventify.domain.model.PageRequest;

import java.time.LocalDateTime;
import java.util.List;

public interface EventService {
    Event createEvent(Event event);

    Event updateEvent(Long id, Event event);

    void deleteEvent(Long id);

    Event getEvent(Long id);

    List<Event> getAllEvents();

    int calculateAvailableTickets(Event event);

    Page<Event> getEvents(PageRequest pageRequest, LocalDateTime from, LocalDateTime to);
}

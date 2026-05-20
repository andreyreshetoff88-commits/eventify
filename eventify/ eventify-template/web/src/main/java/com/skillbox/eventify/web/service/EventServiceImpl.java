package com.skillbox.eventify.web.service;

import com.skillbox.eventify.domain.entity.Event;
import com.skillbox.eventify.domain.exception.EventNotFoundException;
import com.skillbox.eventify.domain.model.Page;
import com.skillbox.eventify.domain.model.PageRequest;
import com.skillbox.eventify.domain.repository.BookingRepository;
import com.skillbox.eventify.domain.repository.EventRepository;
import com.skillbox.eventify.domain.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventServiceImpl implements EventService {
    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;

    @Override
    @Transactional
    public Event createEvent(Event event) {
        return eventRepository.save(event);
    }

    @Override
    @Transactional
    public Event updateEvent(UUID id, Event event) {
        Event existingEvent = eventRepository.findById(id).orElseThrow(() -> new EventNotFoundException(id));

        if (!event.getTitle().isBlank() && !existingEvent.getTitle().equals(event.getTitle())) {
            existingEvent.setTitle(event.getTitle());
        }
        if (!event.getDescription().isBlank() && !existingEvent.getDescription().equals(event.getDescription())) {
            existingEvent.setDescription(event.getDescription());
        }
        if (event.getDateTime() != null && !existingEvent.getDateTime().equals(event.getDateTime())) {
            existingEvent.setDateTime(event.getDateTime());
        }
        if (event.getTotalTickets() > 0 && existingEvent.getTotalTickets() != event.getTotalTickets()) {
            existingEvent.setTotalTickets(event.getTotalTickets());
        }
        if (!event.getCoverUrl().isBlank() && !existingEvent.getCoverUrl().equals(event.getCoverUrl())) {
            existingEvent.setCoverUrl(event.getCoverUrl());
        }

        return eventRepository.save(existingEvent);
    }

    @Override
    @Transactional
    public void deleteEvent(UUID id) {
        Event event = eventRepository.findById(id).orElseThrow(() -> new EventNotFoundException(id));
        eventRepository.delete(event);
    }

    @Override
    public Event getEvent(UUID id) {
        return eventRepository.findById(id).orElseThrow(
                () -> new EventNotFoundException(id)
        );
    }

    @Override
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    @Override
    public int calculateAvailableTickets(Event event) {
        Integer bookedTickets = bookingRepository.sumConfirmedTicketCountByEvent(event);
        if (bookedTickets == null) {
            bookedTickets = 0;
        }
        return event.getTotalTickets() - bookedTickets;
    }

    @Override
    public Page<Event> getEvents(PageRequest pageRequest, LocalDateTime from, LocalDateTime to) {
        return eventRepository.findAll(pageRequest, from, to);
    }
}

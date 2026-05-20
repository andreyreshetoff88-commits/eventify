package com.skillbox.eventify.domain.repository;

import com.skillbox.eventify.domain.entity.Booking;
import com.skillbox.eventify.domain.entity.Event;
import com.skillbox.eventify.domain.entity.User;
import com.skillbox.eventify.domain.model.Page;
import com.skillbox.eventify.domain.model.PageRequest;

import java.util.Optional;
import java.util.UUID;

public interface BookingRepository {
    Booking save(Booking booking);

    Optional<Booking> findById(UUID id);

    Page<Booking> findByUser(User user, PageRequest pageRequest);

    Page<Booking> findAll(PageRequest pageRequest, UUID eventId, boolean unconfirmedOnly);

    void delete(Booking booking);

    boolean existsByUserAndEvent(User user, Event event);

    Integer sumConfirmedTicketCountByEvent(Event event);
}

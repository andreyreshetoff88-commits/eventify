package com.skillbox.eventify.domain.repository;

import com.skillbox.eventify.domain.entity.Booking;
import com.skillbox.eventify.domain.entity.Event;
import com.skillbox.eventify.domain.entity.User;
import com.skillbox.eventify.domain.model.Page;
import com.skillbox.eventify.domain.model.PageRequest;

import java.util.Optional;

public interface BookingRepository {
    Booking save(Booking booking);

    Optional<Booking> findById(Long id);

    Page<Booking> findByUser(User user, PageRequest pageRequest);

    Page<Booking> findAll(PageRequest pageRequest, Long eventId, boolean unconfirmedOnly);

    void delete(Booking booking);

    boolean existsByUserAndEvent(User user, Event event);

    Integer sumConfirmedTicketCountByEvent(Event event);
}

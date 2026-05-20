package com.skillbox.eventify.domain.service;

import com.skillbox.eventify.domain.entity.Booking;
import com.skillbox.eventify.domain.entity.Event;
import com.skillbox.eventify.domain.entity.User;
import com.skillbox.eventify.domain.model.Page;
import com.skillbox.eventify.domain.model.PageRequest;

import java.util.UUID;

public interface BookingService {
    Booking createBooking(User user, Booking booking);

    Booking updateBooking(UUID id, Booking booking);

    void cancelBooking(UUID id);

    Booking getBooking(UUID id);

    Page<Booking> getUserBookings(User user, PageRequest pageRequest);

    Page<Booking> getAllBookings(PageRequest pageRequest, UUID eventId, boolean unconfirmedOnly);

    Booking confirmBooking(UUID id);

    void deleteBooking(UUID id);

    boolean existsByUserAndEvent(User user, Event event);
}

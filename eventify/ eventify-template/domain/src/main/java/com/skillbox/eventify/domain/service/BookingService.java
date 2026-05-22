package com.skillbox.eventify.domain.service;

import com.skillbox.eventify.domain.entity.Booking;
import com.skillbox.eventify.domain.entity.Event;
import com.skillbox.eventify.domain.entity.User;
import com.skillbox.eventify.domain.model.Page;
import com.skillbox.eventify.domain.model.PageRequest;

public interface BookingService {
    Booking createBooking(User user, Booking booking);

    Booking updateBooking(Long id, Booking booking);

    void cancelBooking(Long id);

    Booking getBooking(Long id);

    Page<Booking> getUserBookings(User user, PageRequest pageRequest);

    Page<Booking> getAllBookings(PageRequest pageRequest, Long eventId, boolean unconfirmedOnly);

    Booking confirmBooking(Long id);

    void deleteBooking(Long id);

    boolean existsByUserAndEvent(User user, Event event);
}

package com.skillbox.eventify.web.service;

import com.skillbox.eventify.domain.entity.Booking;
import com.skillbox.eventify.domain.entity.Event;
import com.skillbox.eventify.domain.entity.Status;
import com.skillbox.eventify.domain.entity.User;
import com.skillbox.eventify.domain.exception.BookingNotFoundException;
import com.skillbox.eventify.domain.model.Page;
import com.skillbox.eventify.domain.model.PageRequest;
import com.skillbox.eventify.domain.repository.BookingRepository;
import com.skillbox.eventify.domain.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookingRepository;

    @Override
    @Transactional
    public Booking createBooking(User user, Booking booking) {
        booking.setUser(user);
        booking.setStatus(Status.PENDING);
        booking.setExpiryTime(LocalDateTime.now().plusMinutes(15));
        return bookingRepository.save(booking);
    }

    @Override
    @Transactional
    public Booking updateBooking(UUID id, Booking booking) {
        Booking existingBooking = bookingRepository.findById(id).orElseThrow(
                () -> new BookingNotFoundException(id)
        );

        if (booking.getTicketCount() > 0
                && booking.getTicketCount() != existingBooking.getTicketCount()) {
            existingBooking.setTicketCount(booking.getTicketCount());
        }

        return bookingRepository.save(existingBooking);
    }

    @Override
    @Transactional
    public void cancelBooking(UUID id) {
        Booking booking = bookingRepository.findById(id).orElseThrow(
                () -> new BookingNotFoundException(id)
        );

        if (booking.getStatus() == Status.CONFIRMED || booking.getStatus() == Status.EXPIRED) {
            throw new IllegalStateException("Cannot cancel booking with status " + booking.getStatus());
        }

        booking.setStatus(Status.CANCELLED);
        bookingRepository.save(booking);
    }

    @Override
    public Booking getBooking(UUID id) {
        return bookingRepository.findById(id).orElseThrow(
                () -> new BookingNotFoundException(id)
        );
    }

    @Override
    public Page<Booking> getUserBookings(User user, PageRequest pageRequest) {
        return bookingRepository.findByUser(user, pageRequest);
    }

    @Override
    public Page<Booking> getAllBookings(PageRequest pageRequest, UUID eventId, boolean unconfirmedOnly) {
        return bookingRepository.findAll(pageRequest, eventId, unconfirmedOnly);
    }

    @Override
    @Transactional
    public Booking confirmBooking(UUID id) {
        Booking booking = bookingRepository.findById(id).orElseThrow(
                () -> new BookingNotFoundException(id)
        );
        if (booking.getStatus() != Status.PENDING) {
            throw new IllegalStateException("Cannot confirm booking with status " + booking.getStatus());
        }
        booking.setStatus(Status.CONFIRMED);
        booking.setConfirmedAt(LocalDateTime.now());
        return bookingRepository.save(booking);
    }

    @Override
    @Transactional
    public void deleteBooking(UUID id) {
        Booking booking = bookingRepository.findById(id).orElseThrow(
                () -> new BookingNotFoundException(id)
        );
        if (booking.getStatus() == Status.PENDING || booking.getStatus() == Status.CONFIRMED) {
            throw new IllegalStateException("Cannot cancel booking with status " + booking.getStatus());
        }
        bookingRepository.delete(booking);
    }

    @Override
    public boolean existsByUserAndEvent(User user, Event event) {
        return bookingRepository.existsByUserAndEvent(user, event);
    }
}

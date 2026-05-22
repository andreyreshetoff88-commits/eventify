package com.skillbox.eventify.web.service;

import com.skillbox.eventify.domain.entity.Booking;
import com.skillbox.eventify.domain.entity.Event;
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

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookingRepository;

    @Override
    @Transactional
    public Booking createBooking(User user, Booking booking) {
        booking.setUser(user);
        booking.setConfirmed(false);
        booking.setExpiryTime(LocalDateTime.now().plusMinutes(15));
        booking.setTimezone("UTC");
        return bookingRepository.save(booking);
    }

    @Override
    @Transactional
    public Booking updateBooking(Long id, Booking booking) {
        Booking existingBooking = bookingRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));

        if (booking.getTicketCount() > 0
                && booking.getTicketCount() != existingBooking.getTicketCount()) {
            existingBooking.setTicketCount(booking.getTicketCount());
        }

        return bookingRepository.save(existingBooking);
    }

    @Override
    @Transactional
    public void cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));

        if (booking.isConfirmed()) {
            throw new IllegalStateException("Cannot cancel confirmed booking");
        }

        bookingRepository.delete(booking);
    }

    @Override
    public Booking getBooking(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
    }

    @Override
    public Page<Booking> getUserBookings(User user, PageRequest pageRequest) {
        return bookingRepository.findByUser(user, pageRequest);
    }

    @Override
    public Page<Booking> getAllBookings(PageRequest pageRequest, Long eventId, boolean unconfirmedOnly) {
        return bookingRepository.findAll(pageRequest, eventId, unconfirmedOnly);
    }

    @Override
    @Transactional
    public Booking confirmBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));

        if (booking.isConfirmed()) {
            throw new IllegalStateException("Booking already confirmed");
        }

        booking.setConfirmed(true);
        booking.setConfirmedAt(LocalDateTime.now());
        return bookingRepository.save(booking);
    }

    @Override
    @Transactional
    public void deleteBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
        bookingRepository.delete(booking);
    }

    @Override
    public boolean existsByUserAndEvent(User user, Event event) {
        return bookingRepository.existsByUserAndEvent(user, event);
    }
}
package com.skillbox.eventify.domain.exception;

import java.util.UUID;

public class BookingNotFoundException extends RuntimeException {
    public BookingNotFoundException(UUID bookingId) {
        super("Booking with id " + bookingId + " not found");
    }
}

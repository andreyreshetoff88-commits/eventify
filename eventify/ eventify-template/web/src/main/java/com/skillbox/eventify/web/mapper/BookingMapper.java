package com.skillbox.eventify.web.mapper;

import com.skillbox.eventify.domain.entity.Booking;
import com.skillbox.eventify.domain.entity.Event;
import com.skillbox.eventify.web.dto.response.BookingResponse;

public class BookingMapper {
    public static Booking toBooking(Event event, int ticketCount) {
        Booking booking = new Booking();

        booking.setEvent(event);
        booking.setTicketCount(ticketCount);

        return booking;
    }

    public static BookingResponse toResponse(Booking booking, int availableTickets) {
        BookingResponse bookingResponse = new BookingResponse();

        bookingResponse.setId(booking.getId());
        bookingResponse.setUser(AuthMapper.toResponse(booking.getUser()));
        bookingResponse.setEvent(EventMapper.toResponse(booking.getEvent(), availableTickets));
        bookingResponse.setTicketCount(booking.getTicketCount());
        bookingResponse.setStatus(booking.getStatus());
        bookingResponse.setExpiryTime(booking.getExpiryTime());
        bookingResponse.setCreatedAt(booking.getCreatedAt());
        bookingResponse.setConfirmedAt(booking.getConfirmedAt());

        return bookingResponse;
    }
}

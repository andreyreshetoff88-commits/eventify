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
        BookingResponse response = new BookingResponse();
        response.setId(booking.getId());
        response.setEvent(EventMapper.toResponse(booking.getEvent(), availableTickets));
        response.setCustomerEmail(booking.getUser().getEmail());
        response.setTicketCount(booking.getTicketCount());
        response.setCreatedAt(booking.getCreatedAt());
        response.setExpiryTime(booking.getExpiryTime());
        response.setConfirmed(booking.isConfirmed());
        response.setTimezone(booking.getTimezone());
        return response;
    }
}
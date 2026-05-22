package com.skillbox.eventify.web.dto.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class CreateBookingRequest {
    @NotNull(message = "Event ID is required")
    private Long eventId;

    @Positive(message = "Ticket count must be greater than 0")
    private int ticketCount;
}

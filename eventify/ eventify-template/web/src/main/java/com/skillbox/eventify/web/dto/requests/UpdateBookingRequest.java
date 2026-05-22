package com.skillbox.eventify.web.dto.requests;

import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class UpdateBookingRequest {
    @Positive(message = "Ticket count must be greater than 0")
    private int ticketCount;
}

package com.skillbox.eventify.web.dto.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class CreateBookingRequest {
    @NotNull
    private UUID eventId;
    @Positive
    private int ticketCount;
}

package com.skillbox.eventify.web.dto.requests;

import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateBookingRequest {
    @Positive
    private int ticketCount;
}

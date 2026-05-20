package com.skillbox.eventify.web.dto.response;

import com.skillbox.eventify.domain.entity.Status;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
public class BookingResponse {
    private UUID id;
    private UserResponse user;
    private EventResponse event;
    private int ticketCount;
    private Status status;
    private LocalDateTime expiryTime;
    private LocalDateTime createdAt;
    private LocalDateTime confirmedAt;
}

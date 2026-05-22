package com.skillbox.eventify.web.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BookingResponse {
    private Long id;
    private EventResponse event;
    private String customerEmail;
    private int ticketCount;
    private LocalDateTime createdAt;
    private LocalDateTime expiryTime;
    private boolean confirmed;
    private String timezone;
}

package com.skillbox.eventify.web.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
public class EventResponse {
    private UUID id;
    private String title;
    private String description;
    private LocalDateTime dateTime;
    private int totalTickets;
    private int availableTickets;
    private String coverUrl;
}

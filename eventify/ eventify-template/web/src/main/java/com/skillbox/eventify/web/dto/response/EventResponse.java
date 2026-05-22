package com.skillbox.eventify.web.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EventResponse {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime dateTime;
    private int totalTickets;
    private int availableTickets;
    private String coverUrl;
}

package com.skillbox.eventify.web.dto.requests;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UpdateEventRequest {
    private String title;
    private String description;
    private LocalDateTime dateTime;
    private int totalTickets;
    private String coverUrl;
}

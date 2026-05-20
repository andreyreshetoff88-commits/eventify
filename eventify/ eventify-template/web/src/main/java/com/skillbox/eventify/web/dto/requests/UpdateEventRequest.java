package com.skillbox.eventify.web.dto.requests;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class UpdateEventRequest {
    private String title;
    private String description;
    private LocalDateTime dateTime;
    private int totalTickets;
    private String coverUrl;
}

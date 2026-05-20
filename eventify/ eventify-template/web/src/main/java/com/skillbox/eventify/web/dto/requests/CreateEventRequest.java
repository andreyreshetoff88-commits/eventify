package com.skillbox.eventify.web.dto.requests;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CreateEventRequest {
    @NotBlank
    private String title;
    private String description;
    @NotNull
    @Future
    private LocalDateTime dateTime;
    @Positive
    private int totalTickets;
    private String coverUrl;
}

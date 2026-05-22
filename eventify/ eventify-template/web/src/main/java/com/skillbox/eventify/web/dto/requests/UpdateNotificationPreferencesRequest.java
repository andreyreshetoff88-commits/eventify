package com.skillbox.eventify.web.dto.requests;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class UpdateNotificationPreferencesRequest {
    private boolean notifyNewEvents;
    private boolean notifyUpcoming;

    @Min(1)
    @Max(24)
    private int notifyBeforeHours;
}
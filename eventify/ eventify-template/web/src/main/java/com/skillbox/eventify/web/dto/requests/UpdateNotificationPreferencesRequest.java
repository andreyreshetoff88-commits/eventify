package com.skillbox.eventify.web.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
@Schema(description = "Запрос на обновление настроек уведомлений")
public class UpdateNotificationPreferencesRequest {
    private boolean notifyNewEvents;
    private boolean notifyUpcoming;

    @Min(1)
    @Max(24)
    private int notifyBeforeHours;
}
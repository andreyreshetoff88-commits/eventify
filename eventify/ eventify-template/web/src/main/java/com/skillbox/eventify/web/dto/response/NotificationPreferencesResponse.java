package com.skillbox.eventify.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Настройки уведомлений пользователя")
public class NotificationPreferencesResponse {
    @Schema(description = "Получать уведомления когда добавляются новые мероприятия", example = "true")
    private boolean notifyNewEvents;

    @Schema(description = "Получать напоминания о мероприятиях, забронированных пользователем", example = "true")
    private boolean notifyUpcoming;

    @Schema(description = "Количество часов до начала мероприятия, за которое будет отправлено уведомление", example = "24")
    private int notifyBeforeHours;
}
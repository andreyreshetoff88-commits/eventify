package com.skillbox.eventify.web.mapper;

import com.skillbox.eventify.domain.entity.NotificationPreferences;
import com.skillbox.eventify.web.dto.response.NotificationPreferencesResponse;

public class NotificationPreferencesMapper {

    public static NotificationPreferencesResponse toResponse(NotificationPreferences prefs) {
        NotificationPreferencesResponse response = new NotificationPreferencesResponse();
        response.setNotifyNewEvents(prefs.isNotifyNewEvents());
        response.setNotifyUpcoming(prefs.isNotifyUpcoming());
        response.setNotifyBeforeHours(prefs.getNotifyBeforeHours());
        return response;
    }
}
package com.skillbox.eventify.domain.service;

import com.skillbox.eventify.domain.entity.NotificationPreferences;
import com.skillbox.eventify.domain.entity.User;

public interface NotificationPreferencesService {
    NotificationPreferences getByUser(User user);
    NotificationPreferences update(User user, boolean notifyNewEvents, boolean notifyUpcoming, int notifyBeforeHours);
    void delete(User user);
}
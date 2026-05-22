package com.skillbox.eventify.domain.repository;

import com.skillbox.eventify.domain.entity.NotificationPreferences;
import com.skillbox.eventify.domain.entity.User;

import java.util.Optional;

public interface NotificationPreferencesRepository {
    NotificationPreferences save(NotificationPreferences preferences);
    Optional<NotificationPreferences> findByUser(User user);
    void delete(NotificationPreferences preferences);
}

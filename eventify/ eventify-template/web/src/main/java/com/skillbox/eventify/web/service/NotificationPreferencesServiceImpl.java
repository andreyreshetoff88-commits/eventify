package com.skillbox.eventify.web.service;

import com.skillbox.eventify.domain.entity.NotificationPreferences;
import com.skillbox.eventify.domain.entity.User;
import com.skillbox.eventify.domain.repository.NotificationPreferencesRepository;
import com.skillbox.eventify.domain.service.NotificationPreferencesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationPreferencesServiceImpl implements NotificationPreferencesService {
    private final NotificationPreferencesRepository repository;

    @Override
    public NotificationPreferences getByUser(User user) {
        return repository.findByUser(user)
                .orElseGet(() -> createDefault(user));
    }

    @Override
    @Transactional
    public NotificationPreferences update(User user, boolean notifyNewEvents, boolean notifyUpcoming, int notifyBeforeHours) {
        NotificationPreferences prefs = repository.findByUser(user)
                .orElseGet(() -> createDefault(user));
        prefs.setNotifyNewEvents(notifyNewEvents);
        prefs.setNotifyUpcoming(notifyUpcoming);
        prefs.setNotifyBeforeHours(notifyBeforeHours);
        return repository.save(prefs);
    }

    @Override
    @Transactional
    public void delete(User user) {
        repository.findByUser(user).ifPresent(repository::delete);
    }

    private NotificationPreferences createDefault(User user) {
        NotificationPreferences prefs = new NotificationPreferences();
        prefs.setUser(user);
        prefs.setNotifyNewEvents(false);
        prefs.setNotifyUpcoming(false);
        prefs.setNotifyBeforeHours(24);
        return prefs;
    }
}
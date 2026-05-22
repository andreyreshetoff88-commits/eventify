package com.skillbox.eventify.persistence.repository;

import com.skillbox.eventify.domain.entity.NotificationPreferences;
import com.skillbox.eventify.domain.entity.User;
import com.skillbox.eventify.domain.repository.NotificationPreferencesRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class NotificationPreferencesRepositoryImpl implements NotificationPreferencesRepository {
    private final EntityManager em;

    @Override
    public NotificationPreferences save(NotificationPreferences preferences) {
        if (preferences.getId() == null) {
            em.persist(preferences);
            return preferences;
        } else {
            return em.merge(preferences);
        }
    }

    @Override
    public Optional<NotificationPreferences> findByUser(User user) {
        String jpql = "SELECT n FROM NotificationPreferences n WHERE n.user = :user";
        TypedQuery<NotificationPreferences> query = em.createQuery(jpql, NotificationPreferences.class);
        query.setParameter("user", user);
        return query.getResultList().stream().findFirst();
    }

    @Override
    public void delete(NotificationPreferences preferences) {
        em.remove(preferences);
    }
}
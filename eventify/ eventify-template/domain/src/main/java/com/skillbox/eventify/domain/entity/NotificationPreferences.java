package com.skillbox.eventify.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "notification_preferences")
@Getter
@Setter
public class NotificationPreferences {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "notify_new_events", nullable = false)
    private boolean notifyNewEvents = false;

    @Column(name = "notify_upcoming", nullable = false)
    private boolean notifyUpcoming = false;

    @Column(name = "notify_before_hours", nullable = false)
    private int notifyBeforeHours = 24;
}

package com.skillbox.eventify.domain.repository;

import com.skillbox.eventify.domain.entity.Event;
import com.skillbox.eventify.domain.model.Page;
import com.skillbox.eventify.domain.model.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventRepository {
    Event save(Event event);

    Optional<Event> findById(UUID id);

    List<Event> findAll();

    void delete(Event event);

    Page<Event> findAll(PageRequest pageRequest, LocalDateTime from, LocalDateTime to);
}

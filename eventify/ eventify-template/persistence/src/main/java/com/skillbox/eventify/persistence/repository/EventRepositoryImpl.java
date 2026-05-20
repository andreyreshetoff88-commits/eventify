package com.skillbox.eventify.persistence.repository;

import com.skillbox.eventify.domain.entity.Event;
import com.skillbox.eventify.domain.model.Page;
import com.skillbox.eventify.domain.model.PageRequest;
import com.skillbox.eventify.domain.repository.EventRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class EventRepositoryImpl implements EventRepository {
    private final EntityManager em;

    @Override
    public Event save(Event event) {
        if (event.getId() == null) {
            em.persist(event);
            return event;
        } else {
            return em.merge(event);
        }
    }

    @Override
    public Optional<Event> findById(UUID id) {
        return Optional.ofNullable(em.find(Event.class, id));
    }

    @Override
    public List<Event> findAll() {
        String jpql = "SELECT e FROM Event e ORDER BY createdAt DESC";
        return em.createQuery(jpql, Event.class).getResultList();
    }

    @Override
    public void delete(Event event) {
        em.remove(event);
    }

    @Override
    public Page<Event> findAll(PageRequest pageRequest, LocalDateTime from, LocalDateTime to) {
        String jpql = "SELECT e FROM Event e " +
                "WHERE (:from IS NULL OR e.dateTime >= :from) " +
                "AND (:to IS NULL OR e.dateTime <= :to) " +
                "ORDER BY e." + pageRequest.getSortBy() + " " + pageRequest.getDirection().name();

        TypedQuery<Event> query = em.createQuery(jpql, Event.class);
        query.setParameter("from", from);
        query.setParameter("to", to);
        query.setFirstResult(pageRequest.getOffset());
        query.setMaxResults(pageRequest.size());

        List<Event> events = query.getResultList();

        String countJpql = "SELECT COUNT(e) FROM Event e " +
                "WHERE (:from IS NULL OR e.dateTime >= :from) " +
                "AND (:to IS NULL OR e.dateTime <= :to)";

        TypedQuery<Long> countQuery = em.createQuery(countJpql, Long.class);
        countQuery.setParameter("from", from);
        countQuery.setParameter("to", to);
        long total = countQuery.getSingleResult();

        return new Page<>(events, pageRequest.page(), pageRequest.size(), total);
    }
}

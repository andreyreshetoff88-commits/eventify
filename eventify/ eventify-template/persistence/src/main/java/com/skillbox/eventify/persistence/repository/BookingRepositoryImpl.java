package com.skillbox.eventify.persistence.repository;

import com.skillbox.eventify.domain.entity.Booking;
import com.skillbox.eventify.domain.entity.Event;
import com.skillbox.eventify.domain.entity.Status;
import com.skillbox.eventify.domain.entity.User;
import com.skillbox.eventify.domain.model.Page;
import com.skillbox.eventify.domain.model.PageRequest;
import com.skillbox.eventify.domain.repository.BookingRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class BookingRepositoryImpl implements BookingRepository {
    private final EntityManager em;

    @Override
    public Booking save(Booking booking) {
        if (booking.getId() == null) {
            em.persist(booking);
            return booking;
        } else {
            return em.merge(booking);
        }
    }

    @Override
    public Optional<Booking> findById(UUID id) {
        return Optional.ofNullable(em.find(Booking.class, id));
    }

    @Override
    public Page<Booking> findByUser(User user, PageRequest pageRequest) {
        String jpql = "SELECT b FROM Booking b " +
                "WHERE b.user = :user " +
                "ORDER BY b.createdAt DESC";

        TypedQuery<Booking> query = em.createQuery(jpql, Booking.class);
        query.setParameter("user", user);
        query.setFirstResult(pageRequest.getOffset());
        query.setMaxResults(pageRequest.size());

        List<Booking> bookings = query.getResultList();

        String countJpql = "SELECT COUNT(b) FROM Booking b WHERE b.user = :user";
        TypedQuery<Long> countQuery = em.createQuery(countJpql, Long.class);
        countQuery.setParameter("user", user);
        long total = countQuery.getSingleResult();

        return new Page<>(bookings, pageRequest.page(), pageRequest.size(), total);
    }

    @Override
    public Page<Booking> findAll(PageRequest pageRequest, UUID eventId, boolean unconfirmedOnly) {
        String jpql = "SELECT b FROM Booking b " +
                "WHERE (:eventId IS NULL OR b.event.id = :eventId) " +
                "AND (:unconfirmedOnly = false OR b.status != :confirmedStatus)" +
                "ORDER BY b.createdAt DESC";

        TypedQuery<Booking> query = em.createQuery(jpql, Booking.class);
        query.setParameter("eventId", eventId);
        query.setParameter("unconfirmedOnly", unconfirmedOnly);
        query.setParameter("confirmedStatus", Status.CONFIRMED);
        query.setFirstResult(pageRequest.getOffset());
        query.setMaxResults(pageRequest.size());

        List<Booking> bookings = query.getResultList();

        String countJpql = "SELECT COUNT(b) FROM Booking b " +
                "WHERE (:eventId IS NULL OR b.event.id = :eventId) " +
                "AND (:unconfirmedOnly = false OR b.status != :confirmedStatus)";
        TypedQuery<Long> countQuery = em.createQuery(countJpql, Long.class);
        countQuery.setParameter("eventId", eventId);
        countQuery.setParameter("unconfirmedOnly", unconfirmedOnly);
        countQuery.setParameter("confirmedStatus", Status.CONFIRMED);
        long total = countQuery.getSingleResult();

        return new Page<>(bookings, pageRequest.page(), pageRequest.size(), total);
    }

    @Override
    public void delete(Booking booking) {
        em.remove(booking);
    }

    @Override
    public boolean existsByUserAndEvent(User user, Event event) {
        String jpql = "SELECT COUNT(b) FROM Booking b WHERE b.user = :user AND b.event = :event";
        TypedQuery<Long> query = em.createQuery(jpql, Long.class);
        query.setParameter("user", user);
        query.setParameter("event", event);
        return query.getSingleResult() > 0;
    }

    @Override
    public Integer sumConfirmedTicketCountByEvent(Event event) {
        String jpql = "SELECT SUM(b.ticketCount) FROM Booking b " +
                "WHERE b.event = :event AND b.status = :confirmedStatus";
        TypedQuery<Integer> query = em.createQuery(jpql, Integer.class);
        query.setParameter("event", event);
        query.setParameter("confirmedStatus", Status.CONFIRMED);
        return query.getSingleResult();
    }
}

package com.booking.event_booking.event;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// SPRING DATA JPA: Spring generates the implementation (findAll, findById, save...).
public interface EventRepository extends JpaRepository<Event, Long> {

    // JPQL: queries written against ENTITIES (Event, e.venue), not tables.
    // "join fetch" loads each event AND its venue in ONE SQL query -> no N+1.
    // The time filter and sorting now run in the database, not in Java.
    @Query("""
            select e from Event e
            join fetch e.venue
            where e.startsAt > :now
            order by e.startsAt
            """)
    List<Event> findUpcomingWithVenue(@Param("now") LocalDateTime now);

    // PESSIMISTIC LOCK: Hibernate adds a row lock to the SELECT (like SELECT ... FOR UPDATE).
    // Anyone else asking for the same row this way WAITS until our transaction commits or rolls back.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Event e where e.id = :id")
    Optional<Event> findByIdForUpdate(@Param("id") long id);
}

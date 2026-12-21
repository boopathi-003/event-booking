package com.booking.event_booking.event;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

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
}

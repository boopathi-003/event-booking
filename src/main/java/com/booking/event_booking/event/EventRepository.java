package com.booking.event_booking.event;

import java.util.List;
import java.util.Optional;

// REPOSITORY layer: "how do I store and find events?" Nothing about HTTP, nothing about business rules.
// An interface, so we can swap the in-memory version for a database one later (Topic 2 + Phase 5).
public interface EventRepository {

    List<Event> findAll();

    Optional<Event> findById(long id);

    // Stores a NEW event (its id is ignored) and returns it with the id the repository assigned.
    Event add(Event event);
}

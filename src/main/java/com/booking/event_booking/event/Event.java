package com.booking.event_booking.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Our INTERNAL model of an event (in Phase 5 it becomes a database entity).
// It points to its venue by id, like the events.venue_id foreign key in Topic 5.
// It is never sent to clients directly: the API uses EventResponse instead.
public record Event(long id, long venueId, String name, LocalDateTime startsAt, BigDecimal price) {

    // Same event with the id filled in (used when saving a new one)
    Event withId(long newId) {
        return new Event(newId, venueId, name, startsAt, price);
    }
}

package com.booking.event_booking.event;

import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

// Temporary storage in memory. Replaced by a real database repository in Phase 5;
// the service and controller won't need to change.
@Repository
class InMemoryEventRepository implements EventRepository {

    private final Map<Long, Event> events = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);        // thread-safe id counter (Topic 4)

    InMemoryEventRepository() {
        add(new Event(0, 1, "Coldplay Live", LocalDateTime.parse("2027-01-18T19:00"), new BigDecimal("4500.00")));
        add(new Event(0, 2, "Sunburn Festival", LocalDateTime.parse("2026-12-28T16:00"), new BigDecimal("3000.00")));
        add(new Event(0, 3, "Jazz Night", LocalDateTime.parse("2027-02-05T20:00"), new BigDecimal("800.00")));
        add(new Event(0, 4, "Diwali Mela", LocalDateTime.parse("2026-11-01T18:00"), new BigDecimal("200.00")));  // already over
    }

    @Override
    public List<Event> findAll() {
        return new ArrayList<>(events.values());
    }

    @Override
    public Optional<Event> findById(long id) {
        return Optional.ofNullable(events.get(id));
    }

    @Override
    public Event add(Event event) {
        Event saved = event.withId(nextId.getAndIncrement());
        events.put(saved.id(), saved);
        return saved;
    }
}

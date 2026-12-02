package com.booking.event_booking.event;

import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

// Temporary storage in memory. Replaced by a real database repository in Phase 5;
// the service and controller won't need to change.
@Repository
class InMemoryEventRepository implements EventRepository {

    private final Map<Long, Event> events = new ConcurrentHashMap<>();

    InMemoryEventRepository() {
        save(new Event(1, "Coldplay Live", "Mumbai", LocalDateTime.parse("2027-01-18T19:00"), new BigDecimal("4500.00")));
        save(new Event(2, "Sunburn Festival", "Goa", LocalDateTime.parse("2026-12-28T16:00"), new BigDecimal("3000.00")));
        save(new Event(3, "Jazz Night", "Pune", LocalDateTime.parse("2027-02-05T20:00"), new BigDecimal("800.00")));
        save(new Event(4, "Diwali Mela", "Delhi", LocalDateTime.parse("2026-11-01T18:00"), new BigDecimal("200.00")));  // already over
    }

    private void save(Event event) {
        events.put(event.id(), event);
    }

    @Override
    public List<Event> findAll() {
        return new ArrayList<>(events.values());
    }

    @Override
    public Optional<Event> findById(long id) {
        return Optional.ofNullable(events.get(id));
    }
}

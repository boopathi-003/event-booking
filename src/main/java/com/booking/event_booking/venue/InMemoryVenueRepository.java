package com.booking.event_booking.venue;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

// Temporary in-memory storage. Package-private: other features must go through VenueService.
@Repository
class InMemoryVenueRepository implements VenueRepository {

    private final Map<Long, Venue> venues = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);        // thread-safe id counter (Topic 4)

    InMemoryVenueRepository() {
        add(new Venue(0, "DY Patil Stadium", "Mumbai"));     // venue 1
        add(new Venue(0, "Vagator Beach", "Goa"));           // venue 2
        add(new Venue(0, "Blue Frog", "Pune"));              // venue 3
        add(new Venue(0, "Pragati Maidan", "Delhi"));        // venue 4
    }

    @Override
    public List<Venue> findAll() {
        return new ArrayList<>(venues.values());
    }

    @Override
    public Optional<Venue> findById(long id) {
        return Optional.ofNullable(venues.get(id));
    }

    @Override
    public Venue add(Venue venue) {
        Venue saved = new Venue(nextId.getAndIncrement(), venue.name(), venue.city());
        venues.put(saved.id(), saved);
        return saved;
    }
}

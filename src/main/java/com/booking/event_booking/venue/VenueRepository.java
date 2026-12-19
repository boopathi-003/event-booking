package com.booking.event_booking.venue;

import java.util.List;
import java.util.Optional;

// REPOSITORY layer: how venues are stored and found. An interface, so a database version can replace it later.
public interface VenueRepository {

    List<Venue> findAll();

    Optional<Venue> findById(long id);

    // Stores a NEW venue (its id is ignored) and returns it with the id the repository assigned.
    Venue add(Venue venue);
}

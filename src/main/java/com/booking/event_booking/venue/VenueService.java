package com.booking.event_booking.venue;

import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

// SERVICE layer: the rules about venues. No HTTP, no storage details.
@Service
public class VenueService {

    private final VenueRepository repository;

    public VenueService(VenueRepository repository) {
        this.repository = repository;
    }

    // Rule: venues are listed alphabetically by name.
    public List<Venue> allVenues() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Venue::name))
                .toList();
    }

    // Field rules (name/city required) were already checked by @Valid; here we just store it.
    public Venue createVenue(CreateVenueRequest request) {
        return repository.add(new Venue(0, request.name(), request.city()));
    }

    // Rule: asking for a venue that doesn't exist is an error.
    public Venue getVenue(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new VenueNotFoundException(id));
    }
}

package com.booking.event_booking.event;

import com.booking.event_booking.common.InvalidRequestException;
import com.booking.event_booking.venue.Venue;
import com.booking.event_booking.venue.VenueNotFoundException;
import com.booking.event_booking.venue.VenueService;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

// SERVICE layer: the business rules. Knows nothing about HTTP or how data is stored.
@Service
public class EventService {

    private final EventRepository repository;
    private final VenueService venueService;     // another FEATURE: we talk to its service, never its repository
    private final Clock clock;

    public EventService(EventRepository repository, VenueService venueService, Clock clock) {
        this.repository = repository;
        this.venueService = venueService;
        this.clock = clock;
    }

    // Rule: customers only see events that haven't happened yet, soonest first.
    // city is optional: null means "any city".
    public List<Event> upcomingEvents(String city) {
        LocalDateTime now = LocalDateTime.now(clock);
        return repository.findAll().stream()
                .filter(event -> event.startsAt().isAfter(now))
                .filter(event -> city == null || venueOf(event).city().equalsIgnoreCase(city))
                .sorted(Comparator.comparing(Event::startsAt))
                .toList();
    }

    // Rule: asking for an event that doesn't exist is an error.
    public Event getEvent(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EventNotFoundException(id));
    }

    // Rule: an event must be at a venue that exists.
    // (Field rules like "name required" are checked earlier, by @Valid on CreateEventRequest.)
    public Event createEvent(CreateEventRequest request) {
        try {
            venueService.getVenue(request.venueId());
        } catch (VenueNotFoundException e) {
            // The URL (/events) is fine; the BODY points to a missing venue -> 400, not 404
            throw new InvalidRequestException("Venue " + request.venueId() + " does not exist");
        }
        Event event = new Event(0, request.venueId(), request.name(), request.startsAt(), request.price());
        return repository.add(event);
    }

    public Venue venueOf(Event event) {
        return venueService.getVenue(event.venueId());
    }
}

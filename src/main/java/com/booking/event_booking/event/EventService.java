package com.booking.event_booking.event;

import com.booking.event_booking.common.InvalidRequestException;
import com.booking.event_booking.venue.Venue;
import com.booking.event_booking.venue.VenueNotFoundException;
import com.booking.event_booking.venue.VenueService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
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
        return repository.findUpcomingWithVenue(now).stream()            // ONE query: events + venues, sorted
                .filter(event -> city == null || event.getVenue().getCity().equalsIgnoreCase(city))
                .toList();
    }

    // Rule: asking for an event that doesn't exist is an error.
    public Event getEvent(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EventNotFoundException(id));
    }

    // Take seats from an event and save the new count. (Used by the booking feature.)
    // Read, check and update must not overlap with another booking, so we LOCK the event's row first.
    // The lock lives as long as the transaction: when called from book(), until the booking is saved too.
    @Transactional
    public Event reserveSeats(long eventId, int quantity) {
        Event event = repository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId));
        event.reserveSeats(quantity, LocalDateTime.now(clock));
        return repository.save(event);                   // UPDATE events SET seats_left = ...
    }

    // The opposite: give seats back when a booking is cancelled or expires. Same lock, same reason.
    @Transactional
    public void releaseSeats(long eventId, int quantity) {
        Event event = repository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId));
        event.releaseSeats(quantity);
        repository.save(event);
    }

    // Rule: an event must be at a venue that exists.
    // (Field rules like "name required" are checked earlier, by @Valid on CreateEventRequest.)
    public Event createEvent(CreateEventRequest request) {
        Venue venue;
        try {
            venue = venueService.getVenue(request.venueId());
        } catch (VenueNotFoundException e) {
            // The URL (/events) is fine; the BODY points to a missing venue -> 400, not 404
            throw new InvalidRequestException("Venue " + request.venueId() + " does not exist");
        }
        return repository.save(new Event(venue, request.name(), request.startsAt(), request.price()));
    }
}

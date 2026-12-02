package com.booking.event_booking.event;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

// SERVICE layer: the business rules. Knows nothing about HTTP or how data is stored.
@Service
public class EventService {

    private final EventRepository repository;
    private final Clock clock;

    public EventService(EventRepository repository, Clock clock) {   // constructor injection (Topic 9)
        this.repository = repository;
        this.clock = clock;
    }

    // Rule: customers only see events that haven't happened yet, soonest first.
    public List<Event> upcomingEvents() {
        LocalDateTime now = LocalDateTime.now(clock);
        return repository.findAll().stream()
                .filter(event -> event.startsAt().isAfter(now))
                .sorted(Comparator.comparing(Event::startsAt))
                .toList();
    }

    // Rule: asking for an event that doesn't exist is an error.
    public Event getEvent(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EventNotFoundException(id));
    }
}

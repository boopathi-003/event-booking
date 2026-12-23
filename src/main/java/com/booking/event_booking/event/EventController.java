package com.booking.event_booking.event;

import com.booking.event_booking.venue.Venue;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

// CONTROLLER layer: HTTP in, HTTP out. Translates between DTOs and the service. No business rules.
@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @GetMapping                                          // GET /events   or   GET /events?city=Pune
    public List<EventResponse> list(@RequestParam(required = false) String city) {
        return service.upcomingEvents(city).stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")                                 // GET /events/3
    public EventResponse get(@PathVariable long id) {
        return toResponse(service.getEvent(id));
    }

    @PostMapping                                         // POST /events   with a JSON body
    public ResponseEntity<EventResponse> create(@Valid @RequestBody CreateEventRequest request) {   // @Valid = check the rules first
        Event created = service.createEvent(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()   // http://localhost:8080/events
                .path("/{id}")                                             // + /{id}
                .buildAndExpand(created.getId())                              // + /5
                .toUri();

        return ResponseEntity.created(location)          // 201 Created + Location header
                .body(toResponse(created));
    }

    // Internal Event -> what the client sees
    private EventResponse toResponse(Event event) {
        Venue venue = event.getVenue();                  // Hibernate loads it (LAZY) the first time we touch it
        return new EventResponse(event.getId(), event.getName(), event.getStartsAt(), event.getPrice(),
                event.getSeatsLeft(),
                new EventResponse.VenueInfo(venue.getId(), venue.getName(), venue.getCity()));
    }
}

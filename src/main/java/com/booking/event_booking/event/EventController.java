package com.booking.event_booking.event;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// CONTROLLER layer: HTTP in, HTTP out. No business rules, no data access. Just "translate and delegate".
@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @GetMapping                       // GET /events
    public List<Event> list() {
        return service.upcomingEvents();
    }

    @GetMapping("/{id}")              // GET /events/42
    public Event get(@PathVariable long id) {
        return service.getEvent(id);
    }
}

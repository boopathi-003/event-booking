package com.booking.event_booking.venue;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

// CONTROLLER layer: HTTP in, HTTP out. Translate and delegate to the service.
@RestController
@RequestMapping("/venues")
public class VenueController {

    private final VenueService service;

    public VenueController(VenueService service) {
        this.service = service;
    }

    @GetMapping                       // GET /venues
    public List<Venue> list() {
        return service.allVenues();
    }

    @GetMapping("/{id}")              // GET /venues/1
    public Venue get(@PathVariable long id) {
        return service.getVenue(id);
    }

    @PostMapping                      // POST /venues   with a JSON body
    public ResponseEntity<Venue> create(@Valid @RequestBody CreateVenueRequest request) {
        Venue created = service.createVenue(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()   // http://localhost:8080/venues
                .path("/{id}")
                .buildAndExpand(created.id())                              // -> /venues/5
                .toUri();

        return ResponseEntity.created(location).body(created);            // 201 Created + Location
    }
}

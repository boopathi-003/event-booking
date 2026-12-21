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

// CONTROLLER layer: HTTP in, HTTP out. Entities in the service, DTOs on the wire.
@RestController
@RequestMapping("/venues")
public class VenueController {

    private final VenueService service;

    public VenueController(VenueService service) {
        this.service = service;
    }

    @GetMapping                       // GET /venues
    public List<VenueResponse> list() {
        return service.allVenues().stream().map(VenueResponse::from).toList();
    }

    @GetMapping("/{id}")              // GET /venues/1
    public VenueResponse get(@PathVariable long id) {
        return VenueResponse.from(service.getVenue(id));
    }

    @PostMapping                      // POST /venues   with a JSON body
    public ResponseEntity<VenueResponse> create(@Valid @RequestBody CreateVenueRequest request) {
        Venue created = service.createVenue(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(VenueResponse.from(created));   // 201 Created + Location
    }
}

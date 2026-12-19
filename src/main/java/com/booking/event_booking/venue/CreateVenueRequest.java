package com.booking.event_booking.venue;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// DTO for what the client SENDS to create a venue. No id: the server decides it.
public record CreateVenueRequest(

        @NotBlank @Size(max = 200)          // fits venues.name VARCHAR(200)
        String name,

        @NotBlank @Size(max = 100)          // fits venues.city VARCHAR(100)
        String city
) {
}

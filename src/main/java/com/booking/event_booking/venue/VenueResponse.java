package com.booking.event_booking.venue;

// DTO for what the client RECEIVES. Now that Venue is an entity, we never send it out directly (Topic 13).
public record VenueResponse(long id, String name, String city) {

    static VenueResponse from(Venue venue) {
        return new VenueResponse(venue.getId(), venue.getName(), venue.getCity());
    }
}

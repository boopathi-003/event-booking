package com.booking.event_booking.venue;

// Thrown by the service when a venue id doesn't exist.
// common.GlobalExceptionHandler turns it into 404 Not Found.
public class VenueNotFoundException extends RuntimeException {

    public VenueNotFoundException(long id) {
        super("Venue " + id + " not found");
    }
}

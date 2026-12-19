package com.booking.event_booking.event;

// Thrown by the service when an event id doesn't exist.
// common.GlobalExceptionHandler turns it into 404 Not Found.
public class EventNotFoundException extends RuntimeException {

    public EventNotFoundException(long id) {
        super("Event " + id + " not found");
    }
}

package com.booking.event_booking.event;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Thrown by the service; @ResponseStatus tells Spring to answer 404 when it escapes a controller.
// (Topic 14 replaces this with one central error handler.)
@ResponseStatus(HttpStatus.NOT_FOUND)
public class EventNotFoundException extends RuntimeException {

    public EventNotFoundException(long id) {
        super("Event " + id + " not found");
    }
}

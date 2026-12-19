package com.booking.event_booking.common;

// Thrown by a service when a request is well-formed but breaks a business rule
// (e.g. "venue 99 does not exist"). The global handler turns it into 400 Bad Request.
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}

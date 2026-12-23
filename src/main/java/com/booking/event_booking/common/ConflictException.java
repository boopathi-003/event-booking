package com.booking.event_booking.common;

// Thrown when a request is fine by itself but doesn't fit the CURRENT STATE of the data
// (e.g. confirming a booking that was cancelled). The global handler turns it into 409 Conflict.
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}

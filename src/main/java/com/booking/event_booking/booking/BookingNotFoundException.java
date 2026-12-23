package com.booking.event_booking.booking;

// Thrown when a booking id doesn't exist. common.GlobalExceptionHandler turns it into 404.
public class BookingNotFoundException extends RuntimeException {

    public BookingNotFoundException(long id) {
        super("Booking " + id + " not found");
    }
}

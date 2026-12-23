package com.booking.event_booking.booking;

//  PENDING ──► CONFIRMED ──► CANCELLED
//     ├──────► CANCELLED
//     └──────► EXPIRED
public enum BookingStatus {
    PENDING,      // seats are held, waiting for payment
    CONFIRMED,    // paid
    CANCELLED,    // the customer cancelled, seats given back
    EXPIRED       // not paid in time, seats given back
}

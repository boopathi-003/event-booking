package com.booking.event_booking.user;

public enum Role {
    CUSTOMER,     // books tickets, sees only their own bookings
    ADMIN         // also creates events and venues, and can open every booking
}

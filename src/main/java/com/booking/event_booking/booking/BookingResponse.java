package com.booking.event_booking.booking;

import java.time.LocalDateTime;

// What the client receives about a booking.
public record BookingResponse(long id, long eventId, String eventName, String customerEmail, int quantity,
                              LocalDateTime createdAt) {

    static BookingResponse from(Booking booking) {
        return new BookingResponse(booking.getId(), booking.getEvent().getId(), booking.getEvent().getName(),
                booking.getCustomerEmail(), booking.getQuantity(), booking.getCreatedAt());
    }
}

package com.booking.event_booking.booking;

import java.time.LocalDateTime;

// What the client receives about a booking. expiresAt tells the UI how long the customer has left to pay.
public record BookingResponse(long id, long eventId, String eventName, String customerEmail, int quantity,
                              BookingStatus status, LocalDateTime createdAt, LocalDateTime expiresAt) {

    static BookingResponse from(Booking booking) {
        return new BookingResponse(booking.getId(), booking.getEvent().getId(), booking.getEvent().getName(),
                booking.getCustomerEmail(), booking.getQuantity(), booking.getStatus(), booking.getCreatedAt(),
                booking.getExpiresAt());
    }
}

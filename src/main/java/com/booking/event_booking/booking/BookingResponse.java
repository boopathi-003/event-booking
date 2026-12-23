package com.booking.event_booking.booking;

import com.booking.event_booking.event.Event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// What the client receives about a booking.
// holdSecondsLeft drives the countdown on the screen. Not expiresAt alone: a LocalDateTime has no time zone, so a
// phone in another country (or with a wrong clock) would count down to the wrong moment. Seconds are the same everywhere.
public record BookingResponse(long id, EventInfo event, String customerEmail, int quantity, BigDecimal totalPrice,
                              BookingStatus status, LocalDateTime createdAt, LocalDateTime expiresAt,
                              Long holdSecondsLeft) {

    public record EventInfo(long id, String name, LocalDateTime startsAt, String venueName, String city) {
    }

    static BookingResponse from(Booking booking, LocalDateTime now) {
        Event event = booking.getEvent();
        return new BookingResponse(booking.getId(),
                new EventInfo(event.getId(), event.getName(), event.getStartsAt(),
                        event.getVenue().getName(), event.getVenue().getCity()),
                booking.getCustomerEmail(), booking.getQuantity(), booking.totalPrice(), booking.getStatus(),
                booking.getCreatedAt(), booking.getExpiresAt(), booking.holdSecondsLeft(now));
    }
}

package com.booking.event_booking.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// DTO for what the client RECEIVES. Shaped for the client: the venue is included,
// so a screen can show "Jazz Night at Blue Frog, Pune" with ONE request.
public record EventResponse(long id, String name, LocalDateTime startsAt, BigDecimal price, int seatsLeft,
                            VenueInfo venue) {

    public record VenueInfo(long id, String name, String city) {
    }
}

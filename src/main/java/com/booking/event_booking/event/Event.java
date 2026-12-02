package com.booking.event_booking.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// The data we pass between layers. (In Phase 5 this becomes a database entity.)
public record Event(long id, String name, String city, LocalDateTime startsAt, BigDecimal price) {
}

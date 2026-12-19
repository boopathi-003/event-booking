package com.booking.event_booking.event;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// DTO for what the client SENDS to create an event. No id: the server decides it.
// The annotations are the rules; @Valid in the controller makes Spring check them.
public record CreateEventRequest(

        @NotNull @Positive                          // Long, not long: a primitive can't be "missing" (null)
        Long venueId,

        @NotBlank @Size(max = 200)                  // not null, not "", not "   "; fits the VARCHAR(200) column
        String name,

        @NotNull @Future                            // required, and must be in the future
        LocalDateTime startsAt,

        @NotNull @PositiveOrZero                    // required; 0 = free event, negative = nonsense
        @Digits(integer = 8, fraction = 2)          // fits NUMERIC(10,2): max 8 digits before the point, 2 after
        BigDecimal price
) {
}

package com.booking.event_booking.booking;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// What the client sends to book tickets.
public record CreateBookingRequest(

        @NotBlank @Email
        String customerEmail,

        @NotNull @Positive @Max(10)       // same rule as the DB CHECK: fail fast with a clear 400, not a 500
        Integer quantity
) {
}

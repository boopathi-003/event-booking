package com.booking.event_booking.user;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(@NotBlank String email, @NotBlank String password) {

    @Override
    public String toString() {                   // keep the password out of the logs
        return "LoginRequest[email=" + email + "]";
    }
}

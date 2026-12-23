package com.booking.event_booking.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// No "role" here on purpose: otherwise anyone could register as ADMIN.
public record RegisterRequest(

        @NotBlank @Email @Size(max = 200)
        String email,

        @NotBlank @Size(min = 8, max = 72)       // 72 = the most BCrypt can use
        String password
) {
    @Override
    public String toString() {                   // a record prints every field: keep the password out of the logs
        return "RegisterRequest[email=" + email + "]";
    }
}

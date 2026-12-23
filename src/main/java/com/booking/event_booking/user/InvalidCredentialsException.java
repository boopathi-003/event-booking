package com.booking.event_booking.user;

// Thrown when a login fails. The global handler turns it into 401.
// The message doesn't say WHICH part was wrong: that would tell an attacker which emails exist.
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Wrong email or password");
    }
}

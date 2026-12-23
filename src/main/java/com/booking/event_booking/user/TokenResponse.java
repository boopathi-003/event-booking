package com.booking.event_booking.user;

// The client sends it back on every request:   Authorization: Bearer <accessToken>
public record TokenResponse(String accessToken, String tokenType, long expiresInSeconds) {
}

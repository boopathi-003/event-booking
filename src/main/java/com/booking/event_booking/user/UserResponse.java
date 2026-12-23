package com.booking.event_booking.user;

// What the client sees about a user. The password hash never leaves the server.
public record UserResponse(long id, String email, Role role) {

    static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getRole());
    }
}

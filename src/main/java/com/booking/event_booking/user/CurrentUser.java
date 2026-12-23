package com.booking.event_booking.user;

import org.springframework.security.oauth2.jwt.Jwt;

// Who is making this request. Comes from the checked token, never from the request body.
public record CurrentUser(long id, String email, Role role) {

    public static CurrentUser from(Jwt jwt) {
        return new CurrentUser(Long.parseLong(jwt.getSubject()), jwt.getClaimAsString("email"),
                Role.valueOf(jwt.getClaimAsString("role")));
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}

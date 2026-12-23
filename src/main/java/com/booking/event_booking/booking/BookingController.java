package com.booking.event_booking.booking;

import com.booking.event_booking.user.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
public class BookingController {

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    // Bookings belong to an event, so they are created under it (Topic 13 nesting)
    @PostMapping("/events/{eventId}/bookings")
    public ResponseEntity<BookingResponse> book(@PathVariable long eventId,
                                                @Valid @RequestBody CreateBookingRequest request,
                                                @AuthenticationPrincipal Jwt token) {
        Booking booking = service.book(eventId, request, CurrentUser.from(token));

        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/bookings/{id}")
                .buildAndExpand(booking.getId())
                .toUri();

        return ResponseEntity.created(location).body(BookingResponse.from(booking));
    }

    // Actions on a booking. Not PUT {"status": ...}: the client asks for an action, the server decides the status.
    @PostMapping("/bookings/{id}/confirm")
    public BookingResponse confirm(@PathVariable long id, @AuthenticationPrincipal Jwt token) {
        return BookingResponse.from(service.confirm(id, CurrentUser.from(token)));
    }

    @PostMapping("/bookings/{id}/cancel")
    public BookingResponse cancel(@PathVariable long id, @AuthenticationPrincipal Jwt token) {
        return BookingResponse.from(service.cancel(id, CurrentUser.from(token)));
    }

    @GetMapping("/bookings/{id}")
    public BookingResponse get(@PathVariable long id, @AuthenticationPrincipal Jwt token) {
        return BookingResponse.from(service.getBooking(id, CurrentUser.from(token)));
    }
}

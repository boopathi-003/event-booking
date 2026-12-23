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
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@RestController
public class BookingController {

    private final BookingService service;
    private final Clock clock;

    public BookingController(BookingService service, Clock clock) {
        this.service = service;
        this.clock = clock;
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

        return ResponseEntity.created(location).body(toResponse(booking));
    }

    // Actions on a booking. Not PUT {"status": ...}: the client asks for an action, the server decides the status.
    @PostMapping("/bookings/{id}/confirm")
    public BookingResponse confirm(@PathVariable long id, @AuthenticationPrincipal Jwt token) {
        return toResponse(service.confirm(id, CurrentUser.from(token)));
    }

    @PostMapping("/bookings/{id}/cancel")
    public BookingResponse cancel(@PathVariable long id, @AuthenticationPrincipal Jwt token) {
        return toResponse(service.cancel(id, CurrentUser.from(token)));
    }

    // "My bookings". There is no ?userId=... on purpose: the token already says who is asking.
    @GetMapping("/bookings")
    public List<BookingResponse> mine(@AuthenticationPrincipal Jwt token) {
        return service.myBookings(CurrentUser.from(token)).stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/bookings/{id}")
    public BookingResponse get(@PathVariable long id, @AuthenticationPrincipal Jwt token) {
        return toResponse(service.getBooking(id, CurrentUser.from(token)));
    }

    private BookingResponse toResponse(Booking booking) {
        return BookingResponse.from(booking, LocalDateTime.now(clock));
    }
}

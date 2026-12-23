package com.booking.event_booking.booking;

import com.booking.event_booking.event.Event;
import com.booking.event_booking.event.EventService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

// SERVICE layer for bookings. Booking = TWO database writes that belong together:
//   1. take the seats from the event      (UPDATE events ...)
//   2. record who took them               (INSERT INTO bookings ...)
@Service
public class BookingService {

    private final BookingRepository repository;
    private final EventService eventService;
    private final Clock clock;

    public BookingService(BookingRepository repository, EventService eventService, Clock clock) {
        this.repository = repository;
        this.eventService = eventService;
        this.clock = clock;
    }

    // @Transactional = ALL or NOTHING. Spring opens one database transaction before this method and
    //   - COMMITS it if the method returns normally   -> both the UPDATE and the INSERT are saved
    //   - ROLLS BACK if a RuntimeException escapes      -> the UPDATE is undone too, no "ghost" seats
    @Transactional
    public Booking book(long eventId, CreateBookingRequest request) {
        Event event = eventService.reserveSeats(eventId, request.quantity());       // step 1: UPDATE
        Booking booking = new Booking(event, request.customerEmail(), request.quantity(),
                LocalDateTime.now(clock));
        return repository.save(booking);                                             // step 2: INSERT
    }

    // readOnly = a hint for reads: Hibernate skips checking the loaded objects for changes (faster).
    @Transactional(readOnly = true)
    public Booking getBooking(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
    }
}

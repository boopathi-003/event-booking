package com.booking.event_booking.booking;

import com.booking.event_booking.event.Event;
import com.booking.event_booking.event.EventService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

// SERVICE layer for bookings. Booking = TWO database writes that belong together:
//   1. take the seats from the event      (UPDATE events ...)
//   2. record who took them               (INSERT INTO bookings ...)
@Service
public class BookingService {

    private final BookingRepository repository;
    private final EventService eventService;
    private final Clock clock;
    private final Duration holdDuration;

    public BookingService(BookingRepository repository, EventService eventService, Clock clock,
                          @Value("${booking.hold-duration}") Duration holdDuration) {
        this.repository = repository;
        this.eventService = eventService;
        this.clock = clock;
        this.holdDuration = holdDuration;
    }

    // @Transactional = ALL or NOTHING. Spring opens one database transaction before this method and
    //   - COMMITS it if the method returns normally   -> both the UPDATE and the INSERT are saved
    //   - ROLLS BACK if a RuntimeException escapes      -> the UPDATE is undone too, no "ghost" seats
    @Transactional
    public Booking book(long eventId, CreateBookingRequest request) {
        Event event = eventService.reserveSeats(eventId, request.quantity());       // step 1: UPDATE
        LocalDateTime now = LocalDateTime.now(clock);
        Booking booking = new Booking(event, request.customerEmail(), request.quantity(),
                now, now.plus(holdDuration));                                        // PENDING, held for 10 minutes
        return repository.save(booking);                                             // step 2: INSERT
    }

    // The customer paid. (A real app would call this when the payment provider says "success".)
    @Transactional
    public Booking confirm(long id) {
        Booking booking = lockBooking(id);
        booking.confirm(LocalDateTime.now(clock));
        return booking;              // no save() needed: Hibernate sees the change and UPDATEs at commit ("dirty checking")
    }

    // Two writes again: the status AND the seats. All or nothing.
    @Transactional
    public Booking cancel(long id) {
        Booking booking = lockBooking(id);
        booking.cancel();
        eventService.releaseSeats(booking.getEvent().getId(), booking.getQuantity());
        return booking;
    }

    // Called by BookingExpiryJob. Checks again after locking: the customer may have paid a moment ago.
    @Transactional
    public boolean expire(long id) {
        Booking booking = lockBooking(id);
        if (!booking.expire(LocalDateTime.now(clock))) {
            return false;
        }
        eventService.releaseSeats(booking.getEvent().getId(), booking.getQuantity());
        return true;
    }

    @Transactional(readOnly = true)
    public List<Long> findIdsToExpire() {
        return repository.findIdsToExpire(LocalDateTime.now(clock));
    }

    private Booking lockBooking(long id) {
        return repository.findByIdForUpdate(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
    }

    // readOnly = a hint for reads: Hibernate skips checking the loaded objects for changes (faster).
    @Transactional(readOnly = true)
    public Booking getBooking(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
    }
}

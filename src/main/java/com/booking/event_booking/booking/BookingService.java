package com.booking.event_booking.booking;

import com.booking.event_booking.event.Event;
import com.booking.event_booking.event.EventService;
import com.booking.event_booking.user.CurrentUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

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
    public Booking book(long eventId, CreateBookingRequest request, CurrentUser user) {
        Event event = eventService.reserveSeats(eventId, request.quantity());       // step 1: UPDATE
        LocalDateTime now = LocalDateTime.now(clock);
        Booking booking = new Booking(event, user.id(), user.email(), request.quantity(),
                now, now.plus(holdDuration));                                        // PENDING, held for 10 minutes
        booking = repository.save(booking);                                          // step 2: INSERT
        log.info("Booking {} created: event {}, {} seats, user {}", booking.getId(), eventId, request.quantity(), user.id());
        return booking;
    }

    // The customer paid. (A real app would call this when the payment provider says "success".)
    @Transactional
    public Booking confirm(long id, CurrentUser user) {
        Booking booking = checkAccess(lockBooking(id), user);
        booking.confirm(LocalDateTime.now(clock));
        log.info("Booking {} confirmed", id);
        return booking;              // no save() needed: Hibernate sees the change and UPDATEs at commit ("dirty checking")
    }

    // Two writes again: the status AND the seats. All or nothing.
    @Transactional
    public Booking cancel(long id, CurrentUser user) {
        Booking booking = checkAccess(lockBooking(id), user);
        booking.cancel();
        eventService.releaseSeats(booking.getEvent().getId(), booking.getQuantity());
        log.info("Booking {} cancelled by user {}", id, user.id());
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

    // Being logged in is not enough: it must be YOUR booking (or you are an admin).
    // 404, not 403: a 403 would tell a stranger that this booking exists.
    private static Booking checkAccess(Booking booking, CurrentUser user) {
        if (!booking.belongsTo(user.id()) && !user.isAdmin()) {
            throw new BookingNotFoundException(booking.getId());
        }
        return booking;
    }

    private Booking lockBooking(long id) {
        return repository.findByIdForUpdate(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
    }

    // Only your own, also for an admin. The id comes from the token, so nobody can ask for someone else's list.
    @Transactional(readOnly = true)
    public List<Booking> myBookings(CurrentUser user) {
        return repository.findByUserWithEvent(user.id());
    }

    // readOnly = a hint for reads: Hibernate skips checking the loaded objects for changes (faster).
    @Transactional(readOnly = true)
    public Booking getBooking(long id, CurrentUser user) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
        return checkAccess(booking, user);
    }
}

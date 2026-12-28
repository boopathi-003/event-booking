package com.booking.event_booking;

import com.booking.event_booking.booking.BookingService;
import com.booking.event_booking.booking.CreateBookingRequest;
import com.booking.event_booking.common.InvalidRequestException;
import com.booking.event_booking.event.Event;
import com.booking.event_booking.event.EventRepository;
import com.booking.event_booking.user.AuthService;
import com.booking.event_booking.user.CurrentUser;
import com.booking.event_booking.user.RegisterRequest;
import com.booking.event_booking.user.User;
import com.booking.event_booking.venue.VenueRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

// INTEGRATION test: the whole app with a REAL Postgres, started in Docker just for this test.
// A mock can't show this: the row lock that protects the last seat lives in the database.
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "jwt.secret=a-test-only-secret-that-is-long-enough")
class LastSeatTest {

    static final int CUSTOMERS = 10;

    @Autowired BookingService bookingService;
    @Autowired AuthService authService;
    @Autowired EventRepository events;
    @Autowired VenueRepository venues;

    @Test
    void tenCustomersWantTheLastSeat_onlyOneGetsIt() throws Exception {
        // ARRANGE: an event with one seat left, and a customer
        Event event = new Event(venues.findAll().getFirst(), "Last Seat Show",
                LocalDateTime.now().plusDays(30), new BigDecimal("500"));
        event.reserveSeats(99, LocalDateTime.now());
        long eventId = events.save(event).getId();
        User asha = authService.register(new RegisterRequest("asha@example.com", "a-test-password"));
        CurrentUser customer = new CurrentUser(asha.getId(), asha.getEmail(), asha.getRole());

        // ACT: ten threads wait at the start line, then all click "Book" at the same moment
        CountDownLatch startLine = new CountDownLatch(1);
        List<Future<Boolean>> clicks = new ArrayList<>();
        try (ExecutorService threads = Executors.newFixedThreadPool(CUSTOMERS)) {
            for (int i = 0; i < CUSTOMERS; i++) {
                clicks.add(threads.submit(() -> {
                    startLine.await();
                    try {
                        bookingService.book(eventId, new CreateBookingRequest(1), customer);
                        return true;
                    } catch (InvalidRequestException soldOut) {
                        return false;
                    }
                }));
            }
            startLine.countDown();
        }

        // ASSERT: one winner, and the event is exactly full
        int winners = 0;
        for (Future<Boolean> click : clicks) {
            if (click.get()) winners++;
        }
        assertThat(winners).isEqualTo(1);
        assertThat(events.findById(eventId).orElseThrow().getSeatsLeft()).isZero();
    }
}

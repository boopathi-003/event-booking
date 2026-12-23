package com.booking.event_booking.booking;

import com.booking.event_booking.common.ConflictException;
import com.booking.event_booking.event.Event;
import com.booking.event_booking.event.EventService;
import com.booking.event_booking.user.CurrentUser;
import com.booking.event_booking.user.Role;
import com.booking.event_booking.venue.Venue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// The clock is frozen at NOW, so we can test "10 minutes later" without waiting 10 minutes.
@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);
    static final Clock FIXED_CLOCK = Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    static final CurrentUser ASHA = new CurrentUser(1, "asha@example.com", Role.CUSTOMER);
    static final CurrentUser RAVI = new CurrentUser(2, "ravi@example.com", Role.CUSTOMER);
    static final CurrentUser ADMIN = new CurrentUser(9, "admin@example.com", Role.ADMIN);

    @Mock BookingRepository repository;
    @Mock EventService eventService;

    BookingService service;
    Event jazzNight;

    @BeforeEach
    void setUp() {
        service = new BookingService(repository, eventService, FIXED_CLOCK, Duration.ofMinutes(10));
        jazzNight = new Event(new Venue("Blue Frog", "Pune"), "Jazz Night", NOW.plusDays(60), new BigDecimal("800"));
        ReflectionTestUtils.setField(jazzNight, "id", 3L);
    }

    @Test
    void book_holdsTheSeatsForTenMinutes() {
        when(eventService.reserveSeats(3, 2)).thenReturn(jazzNight);
        when(repository.save(any(Booking.class))).thenAnswer(call -> call.getArgument(0));

        Booking booking = service.book(3, new CreateBookingRequest(2), ASHA);

        assertThat(booking.getStatus()).isEqualTo(BookingStatus.PENDING);
        assertThat(booking.getExpiresAt()).isEqualTo(NOW.plusMinutes(10));
        assertThat(booking.belongsTo(ASHA.id())).isTrue();           // the owner comes from the token
    }

    @Test
    void confirm_inTime_confirms() {
        existingBooking(NOW.plusMinutes(1));

        assertThat(service.confirm(7, ASHA).getStatus()).isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    void confirm_afterTheHoldRanOut_isConflict() {
        Booking booking = existingBooking(NOW);                    // runs out exactly now = too late

        assertThatThrownBy(() -> service.confirm(7, ASHA)).isInstanceOf(ConflictException.class);
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.PENDING);
    }

    @Test
    void cancel_givesTheSeatsBack_butOnlyOnce() {
        existingBooking(NOW.plusMinutes(1));

        assertThat(service.cancel(7, ASHA).getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThatThrownBy(() -> service.cancel(7, ASHA)).isInstanceOf(ConflictException.class);

        verify(eventService).releaseSeats(3, 2);                   // verify = exactly once
    }

    @Test
    void cancel_worksForAConfirmedBookingToo() {
        existingBooking(NOW.plusMinutes(1)).confirm(NOW);

        assertThat(service.cancel(7, ASHA).getStatus()).isEqualTo(BookingStatus.CANCELLED);
        verify(eventService).releaseSeats(3, 2);
    }

    @Test
    void expire_whenNotPaidInTime_givesTheSeatsBack() {
        Booking booking = existingBooking(NOW.minusSeconds(1));

        assertThat(service.expire(7)).isTrue();
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.EXPIRED);
        verify(eventService).releaseSeats(3, 2);
    }

    @Test
    void expire_whenPaidJustInTime_changesNothing() {
        Booking booking = existingBooking(NOW.minusSeconds(1));
        booking.confirm(NOW.minusSeconds(2));

        assertThat(service.expire(7)).isFalse();
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        verify(eventService, never()).releaseSeats(anyLong(), anyInt());
    }

    @Test
    void someoneElsesBooking_looksLikeItDoesNotExist() {
        Booking booking = existingBooking(NOW.plusMinutes(1));

        assertThatThrownBy(() -> service.cancel(7, RAVI)).isInstanceOf(BookingNotFoundException.class);
        assertThatThrownBy(() -> service.confirm(7, RAVI)).isInstanceOf(BookingNotFoundException.class);

        assertThat(booking.getStatus()).isEqualTo(BookingStatus.PENDING);
        verify(eventService, never()).releaseSeats(anyLong(), anyInt());
    }

    @Test
    void admin_mayCancelAnyBooking() {
        existingBooking(NOW.plusMinutes(1));

        assertThat(service.cancel(7, ADMIN).getStatus()).isEqualTo(BookingStatus.CANCELLED);
    }

    @Test
    void holdSecondsLeft_countsDownToZero_andIsEmptyOncePaid() {
        Booking booking = existingBooking(NOW.plusSeconds(90));

        assertThat(booking.holdSecondsLeft(NOW)).isEqualTo(90);
        assertThat(booking.holdSecondsLeft(NOW.plusHours(1))).isZero();      // never negative

        service.confirm(7, ASHA);
        assertThat(booking.holdSecondsLeft(NOW)).isNull();
    }

    // A PENDING booking for 2 seats at Jazz Night, found by the repository as booking 7.
    private Booking existingBooking(LocalDateTime expiresAt) {
        Booking booking = new Booking(jazzNight, ASHA.id(), ASHA.email(), 2, expiresAt.minusMinutes(10), expiresAt);
        ReflectionTestUtils.setField(booking, "id", 7L);
        when(repository.findByIdForUpdate(7L)).thenReturn(Optional.of(booking));
        return booking;
    }
}

package com.booking.event_booking.event;

import com.booking.event_booking.common.ConflictException;
import com.booking.event_booking.common.InvalidRequestException;
import com.booking.event_booking.venue.Venue;
import com.booking.event_booking.venue.VenueNotFoundException;
import com.booking.event_booking.venue.VenueService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// UNIT test: just EventService, with FAKE (mock) collaborators. No Spring, no database, no web server.
// Runs in milliseconds.
@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    // "Now" is frozen, so the test gives the same result today, tomorrow and next year (Topic 11's Clock!)
    static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);
    static final Clock FIXED_CLOCK = Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    @Mock EventRepository repository;     // Mockito creates fakes that do NOTHING until we tell them what to return
    @Mock VenueService venueService;

    EventService service;

    final Venue blueFrog = new Venue("Blue Frog", "Pune");
    final Venue dyPatil = new Venue("DY Patil Stadium", "Mumbai");
    final Event jazzNight = new Event(blueFrog, "Jazz Night", NOW.plusDays(60), new BigDecimal("800.00"));
    final Event coldplay = new Event(dyPatil, "Coldplay Live", NOW.plusDays(48), new BigDecimal("4500.00"));

    @BeforeEach
    void setUp() {
        service = new EventService(repository, venueService, FIXED_CLOCK);   // plain "new": constructor injection pays off
    }

    @Test
    void upcomingEvents_withoutCity_returnsEverythingTheRepositoryFound() {
        // ARRANGE: what the fake repository returns
        when(repository.findUpcomingWithVenue(NOW)).thenReturn(List.of(coldplay, jazzNight));

        // ACT: call the real method
        List<Event> result = service.upcomingEvents(null);

        // ASSERT: check the result
        assertThat(result).containsExactly(coldplay, jazzNight);
    }

    @Test
    void upcomingEvents_filtersByCity_ignoringCase() {
        when(repository.findUpcomingWithVenue(NOW)).thenReturn(List.of(coldplay, jazzNight));

        List<Event> result = service.upcomingEvents("pune");          // lower-case on purpose

        assertThat(result).containsExactly(jazzNight);
    }

    @Test
    void getEvent_whenMissing_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getEvent(99))
                .isInstanceOf(EventNotFoundException.class)
                .hasMessage("Event 99 not found");
    }

    @Test
    void createEvent_atUnknownVenue_isInvalidRequest_andSavesNothing() {
        when(venueService.getVenue(99)).thenThrow(new VenueNotFoundException(99));
        var request = new CreateEventRequest(99L, "Ghost Gig", NOW.plusDays(10), new BigDecimal("100"));

        assertThatThrownBy(() -> service.createEvent(request))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessage("Venue 99 does not exist");

        verify(repository, never()).save(any());                      // ...and nothing reached the database
    }

    @Test
    void reserveSeats_locksTheRow_andTakesTheSeats() {
        when(repository.findByIdForUpdate(3L)).thenReturn(Optional.of(jazzNight));
        when(repository.save(jazzNight)).thenReturn(jazzNight);

        Event result = service.reserveSeats(3, 2);

        assertThat(result.getSeatsLeft()).isEqualTo(98);
    }

    @Test
    void reserveSeats_whenTooFewAreLeft_isInvalidRequest_andSavesNothing() {
        when(repository.findByIdForUpdate(3L)).thenReturn(Optional.of(jazzNight));

        assertThatThrownBy(() -> service.reserveSeats(3, 101))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessage("Only 100 seats left for Jazz Night");

        verify(repository, never()).save(any());
    }

    @Test
    void reserveSeats_whenTheEventHasStarted_isConflict_andSavesNothing() {
        Event startingNow = new Event(blueFrog, "Late Show", NOW, new BigDecimal("500"));   // exactly now = too late
        when(repository.findByIdForUpdate(4L)).thenReturn(Optional.of(startingNow));

        assertThatThrownBy(() -> service.reserveSeats(4, 1))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Booking is closed: Late Show has already started");

        assertThat(startingNow.getSeatsLeft()).isEqualTo(100);
        verify(repository, never()).save(any());
    }

    @Test
    void createEvent_savesTheEventAtItsVenue() {
        when(venueService.getVenue(3)).thenReturn(blueFrog);
        when(repository.save(any(Event.class))).thenAnswer(call -> call.getArgument(0));   // "save" returns what it got
        var request = new CreateEventRequest(3L, "Comedy Night", NOW.plusDays(30), new BigDecimal("600"));

        Event saved = service.createEvent(request);

        assertThat(saved.getName()).isEqualTo("Comedy Night");
        assertThat(saved.getVenue()).isSameAs(blueFrog);
    }
}

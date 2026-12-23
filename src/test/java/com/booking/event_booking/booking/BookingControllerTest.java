package com.booking.event_booking.booking;

import com.booking.event_booking.config.SecurityConfig;
import com.booking.event_booking.event.Event;
import com.booking.event_booking.user.CurrentUser;
import com.booking.event_booking.user.Role;
import com.booking.event_booking.venue.Venue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookingController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "jwt.secret=a-test-only-secret-that-is-long-enough")
class BookingControllerTest {

    static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);

    @Autowired MockMvc mvc;

    @MockitoBean BookingService service;
    @MockitoBean Clock clock;

    @Test
    void myBookings_usesTheUserFromTheToken() throws Exception {
        when(clock.instant()).thenReturn(NOW.toInstant(ZoneOffset.UTC));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);
        when(service.myBookings(new CurrentUser(1, "asha@example.com", Role.CUSTOMER)))
                .thenReturn(List.of(jazzBooking()));

        mvc.perform(get("/bookings").with(jwt().jwt(token -> token
                        .subject("1").claim("email", "asha@example.com").claim("role", "CUSTOMER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].event.name").value("Jazz Night"))
                .andExpect(jsonPath("$[0].event.city").value("Pune"))
                .andExpect(jsonPath("$[0].totalPrice").value(1600))
                .andExpect(jsonPath("$[0].holdSecondsLeft").value(600));
    }

    @Test
    void myBookings_withoutLogin_is401() throws Exception {
        mvc.perform(get("/bookings")).andExpect(status().isUnauthorized());

        verifyNoInteractions(service);
    }

    private static Booking jazzBooking() {
        Event event = new Event(new Venue("Blue Frog", "Pune"), "Jazz Night", NOW.plusDays(60), new BigDecimal("800"));
        ReflectionTestUtils.setField(event, "id", 3L);
        Booking booking = new Booking(event, 1, "asha@example.com", 2, NOW, NOW.plusMinutes(10));
        ReflectionTestUtils.setField(booking, "id", 7L);
        return booking;
    }
}

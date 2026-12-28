package com.booking.event_booking.event;

import com.booking.event_booking.config.SecurityConfig;
import com.booking.event_booking.venue.Venue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// WEB-LAYER test: starts ONLY the MVC part of Spring (DispatcherServlet, our controller, GlobalExceptionHandler,
// Jackson, validation). No database, no real server: MockMvc sends fake HTTP requests straight to the DispatcherServlet.
@WebMvcTest(EventController.class)
@Import(SecurityConfig.class)            // test with our real security rules
@TestPropertySource(properties = "jwt.secret=a-test-only-secret-that-is-long-enough")
class EventControllerTest {

    @Autowired MockMvc mvc;

    @MockitoBean EventService service;    // a Mockito fake, registered as a Spring bean in place of the real service

    @Test
    void getOneEvent_returnsJsonWithItsVenue() throws Exception {
        when(service.getEvent(3)).thenReturn(event(3L, "Jazz Night"));

        mvc.perform(get("/events/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Jazz Night"))
                .andExpect(jsonPath("$.venue.city").value("Pune"));
    }

    @Test
    void getMissingEvent_is404WithProblemDetail() throws Exception {
        when(service.getEvent(99)).thenThrow(new EventNotFoundException(99));

        mvc.perform(get("/events/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Event 99 not found"));
    }

    @Test
    void createWithBadBody_is400WithFieldErrors_andServiceIsNeverCalled() throws Exception {
        mvc.perform(post("/events").with(loggedInAs("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"venueId": 3, "startsAt": "2020-01-01T10:00", "price": -50}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("must not be blank"))
                .andExpect(jsonPath("$.errors.price").value("must be greater than or equal to 0"))
                .andExpect(jsonPath("$.errors.startsAt").value("must be a future date"));

        verify(service, never()).createEvent(any());     // @Valid stopped it at the door
    }

    @Test
    void createWithGoodBody_is201WithLocation() throws Exception {
        when(service.createEvent(any())).thenReturn(event(5L, "Comedy Night"));

        mvc.perform(post("/events").with(loggedInAs("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"venueId": 3, "name": "Comedy Night", "startsAt": "2099-03-10T19:30", "price": 600}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/events/5"))
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    void ourOwnBug_is500_withTheRequestId_butWithoutInternalDetails() throws Exception {
        when(service.getEvent(3)).thenThrow(new IllegalStateException("secret internal detail"));

        var response = mvc.perform(get("/events/3"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Something went wrong on our side"))
                .andReturn().getResponse();

        assertThat(response.getHeader("X-Request-Id")).hasSize(8);
        assertThat(response.getContentAsString())
                .contains("\"requestId\":\"" + response.getHeader("X-Request-Id") + "\"")
                .doesNotContain("secret internal detail");
    }

    @Test
    void createWithoutLogin_is401() throws Exception {
        mvc.perform(post("/events")).andExpect(status().isUnauthorized());
    }

    @Test
    void createAsCustomer_is403_andServiceIsNeverCalled() throws Exception {
        mvc.perform(post("/events").with(loggedInAs("CUSTOMER"))).andExpect(status().isForbidden());

        verify(service, never()).createEvent(any());
    }

    private static RequestPostProcessor loggedInAs(String role) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    // Entities get their ids from the database; in a test we set them by hand.
    private static Event event(long id, String name) {
        Venue venue = new Venue("Blue Frog", "Pune");
        ReflectionTestUtils.setField(venue, "id", 3L);
        Event event = new Event(venue, name, LocalDateTime.of(2099, 1, 1, 20, 0), new BigDecimal("800.00"));
        ReflectionTestUtils.setField(event, "id", id);
        return event;
    }
}

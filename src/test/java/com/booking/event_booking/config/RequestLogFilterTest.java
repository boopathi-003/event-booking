package com.booking.event_booking.config;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RequestLogFilterTest {

    final RequestLogFilter filter = new RequestLogFilter();
    final MockHttpServletResponse response = new MockHttpServletResponse();

    @Test
    void theIdIsThereDuringTheRequest_andGoneAfterwards() throws Exception {
        AtomicReference<String> idDuringRequest = new AtomicReference<>();

        filter.doFilter(new MockHttpServletRequest("GET", "/events"), response,
                (req, res) -> idDuringRequest.set(MDC.get("requestId")));

        assertThat(idDuringRequest.get()).hasSize(8).isEqualTo(response.getHeader("X-Request-Id"));
        assertThat(MDC.get("requestId")).isNull();
    }

    @Test
    void theIdIsRemovedEvenWhenTheRequestFails() {
        assertThatThrownBy(() -> filter.doFilter(new MockHttpServletRequest("GET", "/events"), response,
                (req, res) -> { throw new IllegalStateException("boom"); }))
                .isInstanceOf(IllegalStateException.class);

        assertThat(MDC.get("requestId")).isNull();
    }
}

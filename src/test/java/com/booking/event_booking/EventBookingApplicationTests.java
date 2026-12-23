package com.booking.event_booking;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "jwt.secret=a-test-only-secret-that-is-long-enough")
class EventBookingApplicationTests {

	@Test
	void contextLoads() {
	}

}

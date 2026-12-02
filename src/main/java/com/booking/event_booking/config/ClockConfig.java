package com.booking.event_booking.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

// Clock is a JDK class, so we register it with @Bean (Topic 9). Tests can swap in a fixed clock.
@Configuration
public class ClockConfig {

    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }
}

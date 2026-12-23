package com.booking.event_booking.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

// Switches on @Scheduled methods (background jobs). Without this, Spring ignores them.
@Configuration
@EnableScheduling
public class SchedulingConfig {
}

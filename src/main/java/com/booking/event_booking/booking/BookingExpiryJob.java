package com.booking.event_booking.booking;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// BACKGROUND JOB: nobody sends an HTTP request for this. Spring runs it on a timer.
// It is a separate class on purpose: calling service.expire() from HERE goes through the proxy, so every
// booking gets its own transaction. Inside BookingService, this.expire() would skip the proxy (Session 5, trap 1).
@Component
public class BookingExpiryJob {

    private static final Logger log = LoggerFactory.getLogger(BookingExpiryJob.class);

    private final BookingService service;

    public BookingExpiryJob(BookingService service) {
        this.service = service;
    }

    // fixedDelay = wait this long AFTER the previous run finished, so runs never overlap in this app
    @Scheduled(fixedDelayString = "${booking.expiry-check-interval}")
    public void releaseUnpaidSeats() {
        for (long id : service.findIdsToExpire()) {
            try {
                if (service.expire(id)) {
                    log.info("Booking {} expired, seats released", id);
                }
            } catch (RuntimeException e) {
                log.error("Could not expire booking {}", id, e);      // one bad booking must not stop the others
            }
        }
    }
}

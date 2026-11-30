package com.booking.part2;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;

// ---------------------------------------------------------------
// 1. Stereotypes: @Service / @Repository are @Component with a job title
// ---------------------------------------------------------------
@Repository
class SeatRepository {
    boolean isFree(String seat) { return true; }
}

@Service
class BookingService {
    private final SeatRepository seats;
    private final Clock clock;                 // a JDK class: we can't put @Component on it!

    BookingService(SeatRepository seats, Clock clock) {   // constructor injection
        this.seats = seats;
        this.clock = clock;
    }

    void book(String seat) {
        if (seats.isFree(seat)) {
            System.out.println("  Booked " + seat + " at " + LocalDateTime.now(clock).withNano(0));
        }
    }
}

// ---------------------------------------------------------------
// 2. @Bean: making beans from classes we did NOT write
// ---------------------------------------------------------------
@Configuration
class AppConfig {

    @Bean                                      // "call this method once, keep what it returns as a bean"
    Clock clock() {
        return Clock.systemDefaultZone();
    }
}

// ---------------------------------------------------------------
// 3. Field injection (the old style) vs constructor injection
// ---------------------------------------------------------------
@Service
class FieldInjectedService {
    @Autowired
    private SeatRepository seats;              // Spring sets this AFTER the object is created

    String check(String seat) { return seats.isFree(seat) ? seat + " is free" : seat + " is taken"; }
}

// ---------------------------------------------------------------
// 4. Scopes: singleton (default) vs prototype
// ---------------------------------------------------------------
@Service
class TicketPrinter { }                        // singleton: ONE shared object

@Service
@Scope("prototype")
class ShoppingCart { }                         // prototype: a NEW object every time you ask

// ---------------------------------------------------------------
// 5. The singleton trap: a shared object with a changing field
// ---------------------------------------------------------------
@Service
class BookingCounter {
    private int count = 0;                     // ONE object, shared by EVERY thread...
    void increment() { count++; }              // ...and count++ is NOT one step
    int get() { return count; }
}

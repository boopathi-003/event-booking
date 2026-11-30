package com.booking.part1;

import org.springframework.stereotype.Component;

// The SAME classes as Step1ManualWiring, plus one annotation each: @Component
// = "Spring, please create ONE object of this class and manage it for me."

interface Notifier {
    void send(String to, String message);
}

@Component
class EmailNotifier implements Notifier {
    EmailNotifier() { System.out.println("  created EmailNotifier"); }
    public void send(String to, String message) { System.out.println("  [email to " + to + "] " + message); }
}

// NOT annotated: Spring ignores it during scanning (used in the "two" demo)
class SmsNotifier implements Notifier {
    SmsNotifier() { System.out.println("  created SmsNotifier"); }
    public void send(String to, String message) { System.out.println("  [sms to " + to + "] " + message); }
}

@Component
class EventRepository {
    EventRepository() { System.out.println("  created EventRepository"); }
    String findName(int id) { return id == 3 ? "Jazz Night" : "Unknown"; }
}

@Component
class SeatRepository {
    SeatRepository() { System.out.println("  created SeatRepository"); }
    boolean isFree(int eventId, String seat) { return true; }
}

@Component
class BookingService {
    private final EventRepository events;
    private final SeatRepository seats;
    private final Notifier notifier;

    // No "new" anywhere. Spring sees this constructor and passes in the objects it needs.
    BookingService(EventRepository events, SeatRepository seats, Notifier notifier) {
        System.out.println("  created BookingService");
        this.events = events;
        this.seats = seats;
        this.notifier = notifier;
    }

    void book(int eventId, String seat, String email) {
        if (seats.isFree(eventId, seat)) {
            notifier.send(email, "Booked " + seat + " for " + events.findName(eventId));
        }
    }

    EventRepository events() { return events; }
}

@Component
class EventService {
    private final EventRepository events;
    EventService(EventRepository events) {
        System.out.println("  created EventService");
        this.events = events;
    }
    void list() { System.out.println("  events: " + events.findName(3)); }

    EventRepository events() { return events; }
}

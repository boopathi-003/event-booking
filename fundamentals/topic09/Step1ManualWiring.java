// Topic 9, step 1: wiring objects BY HAND (what life looks like without Spring)
// Run:  java fundamentals/topic09/Step1ManualWiring.java

public class Step1ManualWiring {

    public static void main(String[] args) {
        // WE are the "factory": we must know every class, every constructor, and the right ORDER.
        EventRepository eventRepository = new EventRepository();
        SeatRepository seatRepository = new SeatRepository();
        Notifier notifier = new EmailNotifier();
        BookingService bookingService = new BookingService(eventRepository, seatRepository, notifier);

        // A second service that needs the SAME repository: we must remember to pass the same one
        EventService eventService = new EventService(eventRepository);

        bookingService.book(3, "A3", "ravi@example.com");
        eventService.list();
    }
}

// ----- the classes (constructor injection, as in Topic 2) -----

interface Notifier {
    void send(String to, String message);
}

class EmailNotifier implements Notifier {
    EmailNotifier() { System.out.println("  created EmailNotifier"); }
    public void send(String to, String message) { System.out.println("  [email to " + to + "] " + message); }
}

class EventRepository {
    EventRepository() { System.out.println("  created EventRepository"); }
    String findName(int id) { return id == 3 ? "Jazz Night" : "Unknown"; }
}

class SeatRepository {
    SeatRepository() { System.out.println("  created SeatRepository"); }
    boolean isFree(int eventId, String seat) { return true; }
}

class BookingService {
    private final EventRepository events;
    private final SeatRepository seats;
    private final Notifier notifier;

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
}

class EventService {
    private final EventRepository events;
    EventService(EventRepository events) {
        System.out.println("  created EventService");
        this.events = events;
    }
    void list() { System.out.println("  events: " + events.findName(3)); }
}

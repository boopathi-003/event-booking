package com.booking.part1;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

// Topic 9: let the Spring container create and wire our objects.
// Run (from the repo root):
//   ./mvnw -q -f fundamentals/topic09/spring-di/pom.xml compile exec:java -Dexec.mainClass=com.booking.part1.App
// Error demos: add -Dexec.args=missing   or   -Dexec.args=two
public class App {

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "scan";

        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        switch (mode) {
            // Normal: "look through package com.booking.part1 for @Component classes"
            case "scan" -> context.scan("com.booking.part1");
            // Mistake 1: SeatRepository is NOT registered, but BookingService needs it
            case "missing" -> context.register(BookingService.class, EventRepository.class, EmailNotifier.class);
            // Mistake 2: TWO Notifiers, and BookingService asks for "a Notifier"
            case "two" -> context.register(BookingService.class, EventRepository.class, SeatRepository.class,
                                           EmailNotifier.class, SmsNotifier.class);
        }

        System.out.println("Starting the container...");
        context.refresh();                                   // Spring creates + wires everything HERE
        System.out.println("Container ready.\n");

        BookingService bookingService = context.getBean(BookingService.class);   // "give me the object"
        EventService eventService = context.getBean(EventService.class);

        bookingService.book(3, "A3", "ravi@example.com");
        eventService.list();

        // Are both services sharing ONE EventRepository object?
        System.out.println("\nSame EventRepository object? " + (bookingService.events() == eventService.events()));

        context.close();
    }
}

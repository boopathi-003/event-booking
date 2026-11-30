package com.booking.part2;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.ArrayList;
import java.util.List;

// Topic 9, part 2: @Service/@Repository, @Bean, field vs constructor injection, scopes, the singleton trap
// Run (from the repo root):
//   ./mvnw -q -f fundamentals/topic09/spring-di/pom.xml compile exec:java -Dexec.mainClass=com.booking.part2.App
public class App {

    public static void main(String[] args) throws Exception {
        var context = new AnnotationConfigApplicationContext("com.booking.part2");   // scan + refresh in one go

        System.out.println("=== 1 + 2. @Service, @Repository and a @Bean Clock ===");
        context.getBean(BookingService.class).book("A3");

        System.out.println("\n=== 3. Field injection ===");
        System.out.println("  From Spring:  " + context.getBean(FieldInjectedService.class).check("A3"));
        try {
            FieldInjectedService mine = new FieldInjectedService();   // e.g. in a unit test, no Spring
            System.out.println("  With new:     " + mine.check("A3"));
        } catch (NullPointerException e) {
            System.out.println("  With new:     NullPointerException! the field 'seats' is null");
        }
        // new BookingService();   <- constructor injection: this would not even COMPILE

        System.out.println("\n=== 4. Scopes ===");
        System.out.println("  TicketPrinter same object? " +
                (context.getBean(TicketPrinter.class) == context.getBean(TicketPrinter.class)));
        System.out.println("  ShoppingCart  same object? " +
                (context.getBean(ShoppingCart.class) == context.getBean(ShoppingCart.class)));

        System.out.println("\n=== 5. The singleton trap: 8 threads x 100,000 bookings ===");
        BookingCounter counter = context.getBean(BookingCounter.class);
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < 8; t++) {
            Thread thread = new Thread(() -> {
                for (int i = 0; i < 100_000; i++) counter.increment();
            });
            threads.add(thread);
            thread.start();
        }
        for (Thread thread : threads) thread.join();
        System.out.println("  Expected: 800000");
        System.out.println("  Got:      " + counter.get());

        context.close();
    }
}

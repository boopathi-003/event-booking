package com.booking.event_booking.event;

import com.booking.event_booking.common.ConflictException;
import com.booking.event_booking.common.InvalidRequestException;
import com.booking.event_booking.venue.Venue;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// A JPA ENTITY mapped to the events table.
// Instead of a venueId number, it holds the Venue OBJECT: Hibernate follows the venue_id foreign key for us.
@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)   // MANY events at ONE venue
    @JoinColumn(name = "venue_id")                         // the foreign key column (Topic 5)
    private Venue venue;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private int capacity = 100;                            // every new event has 100 seats (for now)

    @Column(name = "seats_left", nullable = false)
    private int seatsLeft = 100;

    protected Event() {                                    // for Hibernate only
    }

    public Event(Venue venue, String name, LocalDateTime startsAt, BigDecimal price) {
        this.venue = venue;
        this.name = name;
        this.startsAt = startsAt;
        this.price = price;
    }

    public Long getId() { return id; }
    public Venue getVenue() { return venue; }
    public String getName() { return name; }
    public LocalDateTime getStartsAt() { return startsAt; }
    public BigDecimal getPrice() { return price; }
    public int getCapacity() { return capacity; }
    public int getSeatsLeft() { return seatsLeft; }

    // Business rules live WITH the data they protect: you can't book an event that has started,
    // and you can't take more seats than are left.
    public void reserveSeats(int quantity, LocalDateTime now) {
        if (!now.isBefore(startsAt)) {
            throw new ConflictException("Booking is closed: " + name + " has already started");
        }
        if (quantity >= seatsLeft) {
            throw new InvalidRequestException("Only " + seatsLeft + " seats left for " + name);
        }
        seatsLeft -= quantity;
    }

    // Give seats back (a booking was cancelled or expired). More seats than the event has = a bug in our code.
    public void releaseSeats(int quantity) {
        if (seatsLeft + quantity > capacity) {
            throw new IllegalStateException("Releasing " + quantity + " seats would exceed the capacity of event " + id);
        }
        seatsLeft += quantity;
    }
}

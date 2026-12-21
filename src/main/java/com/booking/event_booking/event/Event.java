package com.booking.event_booking.event;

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
}

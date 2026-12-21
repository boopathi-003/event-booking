package com.booking.event_booking.venue;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// A JPA ENTITY: Hibernate maps this class to the venues table, and each object to one row.
// It's a class, not a record: Hibernate needs a no-arg constructor and sets fields itself (Topic 2).
@Entity
@Table(name = "venues")
public class Venue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // the database generates it (GENERATED ... AS IDENTITY)
    private Long id;                                       // Long, not long: null = "not saved yet"

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, length = 100)
    private String city;

    protected Venue() {                                    // for Hibernate only
    }

    public Venue(String name, String city) {
        this.name = name;
        this.city = city;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCity() { return city; }
}

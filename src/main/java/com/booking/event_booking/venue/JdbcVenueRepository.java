package com.booking.event_booking.venue;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// Venues stored in Postgres, using Spring's JdbcTemplate.
// Same interface as the old in-memory version, so VenueService and VenueController did not change.
@Repository
class JdbcVenueRepository implements VenueRepository {

    // How to turn ONE row of the result into ONE Venue. Written once, reused by every query.
    private static final RowMapper<Venue> VENUE_ROW = (rs, rowNum) -> new Venue(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("city"));

    private final JdbcTemplate jdbc;      // auto-configured by Spring Boot (Topic 10), backed by the Hikari pool

    JdbcVenueRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Venue> findAll() {
        return jdbc.query("SELECT id, name, city FROM venues", VENUE_ROW);
    }

    @Override
    public Optional<Venue> findById(long id) {
        return jdbc.query("SELECT id, name, city FROM venues WHERE id = ?", VENUE_ROW, id)   // ? = safe (Topic 7)
                .stream()
                .findFirst();
    }

    @Override
    public Venue add(Venue venue) {
        // RETURNING id: Postgres hands back the id it generated, in the same round trip
        Long id = jdbc.queryForObject(
                "INSERT INTO venues (name, city) VALUES (?, ?) RETURNING id",
                Long.class,
                venue.name(), venue.city());
        return new Venue(id, venue.name(), venue.city());
    }
}

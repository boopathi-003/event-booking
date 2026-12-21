package com.booking.event_booking.event;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// Events stored in Postgres, using Spring's JdbcTemplate.
// Same interface as the old in-memory version, so EventService and EventController did not change.
@Repository
class JdbcEventRepository implements EventRepository {

    private static final String COLUMNS = "id, venue_id, name, starts_at, price";

    // One row -> one Event. SQL types become Java types here.
    private static final RowMapper<Event> EVENT_ROW = (rs, rowNum) -> new Event(
            rs.getLong("id"),
            rs.getLong("venue_id"),
            rs.getString("name"),
            rs.getObject("starts_at", LocalDateTime.class),     // TIMESTAMP     -> LocalDateTime
            rs.getBigDecimal("price"));                         // NUMERIC(10,2) -> BigDecimal

    private final JdbcTemplate jdbc;

    JdbcEventRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Event> findAll() {
        return jdbc.query("SELECT " + COLUMNS + " FROM events", EVENT_ROW);
    }

    @Override
    public Optional<Event> findById(long id) {
        return jdbc.query("SELECT " + COLUMNS + " FROM events WHERE id = ?", EVENT_ROW, id)
                .stream()
                .findFirst();
    }

    @Override
    public Event add(Event event) {
        Long id = jdbc.queryForObject(
                "INSERT INTO events (venue_id, name, starts_at, price) VALUES (?, ?, ?, ?) RETURNING id",
                Long.class,
                event.venueId(), event.name(), event.startsAt(), event.price());
        return event.withId(id);
    }
}

-- Topic 5, part 2: the real booking schema — venues, events, seats, bookings
-- Run inside psql, connected to event_booking:
--   \i fundamentals/topic05/03_booking_schema.sql

DROP TABLE IF EXISTS bookings, seats, events, venues;   -- start fresh

-- A place. Its city lives HERE, once (not copied into every event).
CREATE TABLE venues (
    id    BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name  VARCHAR(200) NOT NULL,
    city  VARCHAR(100) NOT NULL
);

-- A show at a venue. venue_id POINTS TO a row in venues (foreign key).
CREATE TABLE events (
    id         BIGINT        GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    venue_id   BIGINT        NOT NULL REFERENCES venues(id),
    name       VARCHAR(200)  NOT NULL,
    starts_at  TIMESTAMP     NOT NULL,
    price      NUMERIC(10,2) NOT NULL CHECK (price >= 0)
);

-- A physical seat inside a venue. "A1" can exist only once per venue.
CREATE TABLE seats (
    id           BIGINT      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    venue_id     BIGINT      NOT NULL REFERENCES venues(id),
    row_label    VARCHAR(5)  NOT NULL,
    seat_number  INT         NOT NULL,
    UNIQUE (venue_id, row_label, seat_number)
);

-- A person holding a seat for an event.
-- UNIQUE (event_id, seat_id): the SAME seat can't be booked twice for the SAME event.
CREATE TABLE bookings (
    id              BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    event_id        BIGINT       NOT NULL REFERENCES events(id),
    seat_id         BIGINT       NOT NULL REFERENCES seats(id),
    customer_email  VARCHAR(200) NOT NULL,
    booked_at       TIMESTAMP    NOT NULL DEFAULT now(),
    UNIQUE (event_id, seat_id)
);

-- ---------- sample data (ids are 1, 2, 3... in insert order) ----------
INSERT INTO venues (name, city) VALUES
    ('DY Patil Stadium', 'Mumbai'),     -- venue 1
    ('Vagator Beach',    'Goa'),        -- venue 2
    ('Blue Frog',        'Pune');       -- venue 3

INSERT INTO events (venue_id, name, starts_at, price) VALUES
    (1, 'Coldplay Live',       '2027-01-18 19:00', 4500.00),   -- event 1
    (2, 'Sunburn Festival',    '2026-12-28 16:00', 3000.00),   -- event 2
    (3, 'Jazz Night',          '2027-02-05 20:00',  800.00),   -- event 3
    (1, 'Coldplay Live Day 2', '2027-01-19 19:00', 4500.00);   -- event 4

INSERT INTO seats (venue_id, row_label, seat_number) VALUES
    (3, 'A', 1), (3, 'A', 2), (3, 'A', 3), (3, 'B', 1), (3, 'B', 2),   -- seats 1-5 at Blue Frog
    (1, 'A', 1), (1, 'A', 2);                                          -- seats 6-7 at DY Patil

INSERT INTO bookings (event_id, seat_id, customer_email) VALUES
    (3, 1, 'ravi@example.com'),    -- Jazz Night, A1
    (3, 2, 'priya@example.com'),   -- Jazz Night, A2
    (1, 6, 'ravi@example.com');    -- Coldplay,   A1

-- ---------- JOINs: put the pieces back together ----------

-- Q1. Every event with its venue and city
SELECT e.name AS event, v.name AS venue, v.city
FROM events e
JOIN venues v ON v.id = e.venue_id
ORDER BY e.starts_at;

-- Q2. Who booked which seat for which event
SELECT b.customer_email, e.name AS event, s.row_label || s.seat_number AS seat
FROM bookings b
JOIN events e ON e.id = b.event_id
JOIN seats  s ON s.id = b.seat_id
ORDER BY b.id;

-- Q3. FREE seats for Jazz Night (event 3): seats with NO matching booking
SELECT s.row_label || s.seat_number AS free_seat
FROM seats s
JOIN events e        ON e.venue_id = s.venue_id
LEFT JOIN bookings b ON b.seat_id = s.id AND b.event_id = e.id
WHERE e.id = 3
  AND b.id IS NULL
ORDER BY s.row_label, s.seat_number;

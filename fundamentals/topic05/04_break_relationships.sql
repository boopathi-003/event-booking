-- Topic 5, part 2: try to break the relationships. Every one should be refused.
-- Run after 03_booking_schema.sql:
--   \i fundamentals/topic05/04_break_relationships.sql

-- Bad 1: Amit books Jazz Night seat A1... which Ravi already has
INSERT INTO bookings (event_id, seat_id, customer_email) VALUES (3, 1, 'amit@example.com');

-- Bad 2: an event at venue 99, which doesn't exist
INSERT INTO events (venue_id, name, starts_at, price) VALUES (99, 'Ghost Gig', '2027-03-01 18:00', 500.00);

-- Bad 3: delete Blue Frog while Jazz Night still points to it
DELETE FROM venues WHERE id = 3;

-- Bad 4: a negative price
INSERT INTO events (venue_id, name, starts_at, price) VALUES (3, 'Refund Party', '2027-03-01 18:00', -100.00);

-- Still the same data?
SELECT (SELECT count(*) FROM events) AS events, (SELECT count(*) FROM bookings) AS bookings;

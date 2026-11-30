-- Topic 5, part 1: let's try to put BAD data in. The database should refuse.
-- Run after 01_first_table.sql:
--   \i fundamentals/topic05/02_break_it.sql

-- Bad 1: an event with no name
INSERT INTO events (city, starts_at, price) VALUES ('Delhi', '2027-03-01 18:00', 500.00);

-- Bad 2: choosing our own id (the database owns ids)
INSERT INTO events (id, name, city, starts_at, price) VALUES (1, 'Fake Show', 'Delhi', '2027-03-01 18:00', 500.00);

-- Bad 3: text where a number belongs
INSERT INTO events (name, city, starts_at, price) VALUES ('Comedy Night', 'Delhi', '2027-03-01 18:00', 'free');

-- Still only our 3 good rows?
SELECT count(*) FROM events;

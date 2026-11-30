-- Topic 5, part 1: our first table
-- Run inside psql, connected to the event_booking database:
--   \i fundamentals/topic05/01_first_table.sql

DROP TABLE IF EXISTS events;          -- start fresh every time we run this file

-- 1. The "shape" of the data: like a Java record, but stored on disk
CREATE TABLE events (
    id         BIGINT        GENERATED ALWAYS AS IDENTITY PRIMARY KEY,  -- DB picks the id (1, 2, 3...)
    name       VARCHAR(200)  NOT NULL,                                  -- text, max 200 chars, required
    city       VARCHAR(100)  NOT NULL,
    starts_at  TIMESTAMP     NOT NULL,                                  -- date + time
    price      NUMERIC(10,2) NOT NULL                                   -- exact money: never use double!
);

-- 2. Add rows (notice: we do NOT send an id, just like NewEvent in Topic 4)
INSERT INTO events (name, city, starts_at, price) VALUES
    ('Coldplay Live',    'Mumbai', '2027-01-18 19:00', 4500.00),
    ('Sunburn Festival', 'Goa',    '2026-12-28 16:00', 3000.00),
    ('Jazz Night',       'Pune',   '2027-02-05 20:00',  800.00);

-- 3. Read them back
SELECT * FROM events;

-- 4. Only some columns, only some rows
SELECT name, price FROM events WHERE city = 'Mumbai';

-- 5. Sorted, most expensive first
SELECT name, price FROM events ORDER BY price DESC;

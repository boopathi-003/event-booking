-- Flyway migration 1: the tables (same design as Topic 5's 03_booking_schema.sql).
-- Flyway runs this ONCE, at app startup, and records it in the flyway_schema_history table.
-- Never edit a migration after it has run: add a new V2, V3... file instead (Topic 20).

CREATE TABLE venues (
    id    BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name  VARCHAR(200) NOT NULL,
    city  VARCHAR(100) NOT NULL
);

CREATE TABLE events (
    id         BIGINT        GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    venue_id   BIGINT        NOT NULL REFERENCES venues(id),
    name       VARCHAR(200)  NOT NULL,
    starts_at  TIMESTAMP     NOT NULL,
    price      NUMERIC(10,2) NOT NULL CHECK (price >= 0)
);

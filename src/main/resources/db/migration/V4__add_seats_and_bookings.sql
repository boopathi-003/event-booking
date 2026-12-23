-- Flyway migration 4: how many seats an event has, and who booked them.

-- Existing events get 100 seats each (the DEFAULT fills in the old rows).
ALTER TABLE events
    ADD COLUMN capacity   INT NOT NULL DEFAULT 100,
    ADD COLUMN seats_left INT NOT NULL DEFAULT 100 CHECK (seats_left >= 0);

CREATE TABLE bookings (
    id              BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    event_id        BIGINT       NOT NULL REFERENCES events(id),
    customer_email  VARCHAR(200) NOT NULL,
    quantity        INT          NOT NULL CHECK (quantity BETWEEN 1 AND 10),   -- max 10 tickets per booking
    created_at      TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_bookings_event_id ON bookings (event_id);

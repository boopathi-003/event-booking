-- Flyway migration 5: a booking now has a lifecycle: PENDING -> CONFIRMED, CANCELLED or EXPIRED.

-- Old bookings were final when they were made, so the existing rows become CONFIRMED...
ALTER TABLE bookings
    ADD COLUMN status     VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED'
        CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED', 'EXPIRED')),
    ADD COLUMN expires_at TIMESTAMP;

-- ...but new rows must always say their status, so the default is removed again.
ALTER TABLE bookings ALTER COLUMN status DROP DEFAULT;

-- The expiry job only looks for PENDING rows: a PARTIAL index covers just those and stays small.
CREATE INDEX idx_bookings_pending_expires_at ON bookings (expires_at) WHERE status = 'PENDING';

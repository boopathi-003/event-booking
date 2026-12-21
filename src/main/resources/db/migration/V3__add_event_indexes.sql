-- Flyway migration 3: indexes. A NEW file; V1 and V2 are never edited after they have run.

-- "Upcoming events, soonest first" filters and sorts by starts_at.
-- Without an index Postgres reads EVERY row (a "sequential scan"); with it, it jumps straight to the range.
CREATE INDEX idx_events_starts_at ON events (starts_at);

-- Postgres does NOT index foreign keys automatically. Joins on events.venue_id (and deleting a venue)
-- would otherwise scan the whole events table.
CREATE INDEX idx_events_venue_id ON events (venue_id);

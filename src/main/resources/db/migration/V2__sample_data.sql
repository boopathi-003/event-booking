-- Flyway migration 2: the same sample data the in-memory repositories had.
-- In a fresh database the identity ids come out as 1, 2, 3, 4 in insert order.

INSERT INTO venues (name, city) VALUES
    ('DY Patil Stadium', 'Mumbai'),     -- venue 1
    ('Vagator Beach',    'Goa'),        -- venue 2
    ('Blue Frog',        'Pune'),       -- venue 3
    ('Pragati Maidan',   'Delhi');      -- venue 4

INSERT INTO events (venue_id, name, starts_at, price) VALUES
    (1, 'Coldplay Live',    '2027-01-18 19:00', 4500.00),
    (2, 'Sunburn Festival', '2026-12-28 16:00', 3000.00),
    (3, 'Jazz Night',       '2027-02-05 20:00',  800.00),
    (4, 'Diwali Mela',      '2026-11-01 18:00',  200.00);   -- already over

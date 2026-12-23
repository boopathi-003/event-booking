-- Flyway migration 6: people can register and log in, and every new booking has an owner.

CREATE TABLE users (
    id             BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email          VARCHAR(200) NOT NULL UNIQUE CHECK (email = lower(email)),   -- Asha@x.com and asha@x.com are one person
    password_hash  VARCHAR(100) NOT NULL,                                       -- never the password itself
    role           VARCHAR(20)  NOT NULL CHECK (role IN ('CUSTOMER', 'ADMIN')),
    created_at     TIMESTAMP    NOT NULL
);

-- Nullable: bookings made before login existed have no owner (only an admin can open those).
ALTER TABLE bookings ADD COLUMN user_id BIGINT REFERENCES users(id);

CREATE INDEX idx_bookings_user_id ON bookings (user_id);

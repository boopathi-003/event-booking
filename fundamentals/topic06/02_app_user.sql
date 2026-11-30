-- Topic 6: a separate, LIMITED user for our app (never let the app log in as postgres)
-- Run inside psql as postgres, connected to event_booking:
--   \c event_booking
--   \i fundamentals/topic06/02_app_user.sql
-- Then set its password yourself (it is never shown on screen or saved in history):
--   \password booking_app

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'booking_app') THEN
        CREATE ROLE booking_app LOGIN;          -- can log in, but is NOT a superuser
    END IF;
END $$;

-- What the app may do: connect, and read/write rows. Nothing else.
GRANT CONNECT ON DATABASE event_booking TO booking_app;
GRANT USAGE ON SCHEMA public TO booking_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO booking_app;

-- Check: what can booking_app do on each table?
SELECT table_name, string_agg(privilege_type, ', ' ORDER BY privilege_type) AS allowed
FROM information_schema.role_table_grants
WHERE grantee = 'booking_app'
GROUP BY table_name
ORDER BY table_name;

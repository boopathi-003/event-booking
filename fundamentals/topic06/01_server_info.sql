-- Topic 6: look inside YOUR Postgres server
-- Run inside psql as the postgres user:
--   \i fundamentals/topic06/01_server_info.sql

SELECT version();                 -- which Postgres is this?
SHOW port;                        -- which "phone extension" it listens on
SHOW listen_addresses;            -- which network cards it accepts calls from ('*' = all of them)
SHOW max_connections;             -- how many clients can be connected at once
SHOW data_directory;              -- where the actual data files live on disk
SHOW config_file;                 -- the main settings file
SHOW hba_file;                    -- the "who may connect, and how" file

-- All databases on this ONE server
SELECT datname FROM pg_database ORDER BY datname;

-- All users (Postgres calls them "roles")
SELECT rolname, rolsuper, rolcanlogin FROM pg_roles WHERE rolname NOT LIKE 'pg\_%' ORDER BY rolname;

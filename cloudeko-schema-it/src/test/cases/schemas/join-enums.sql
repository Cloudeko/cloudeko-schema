-- Converts the enum of a table that moves to a schema with the same enum, and back.
-- databases: postgresql, mariadb, sqlserver
-- migrate: v13
INSERT INTO config.config_projects (id, state) VALUES (1, 'ARCHIVED');
-- migrate: v12
-- expect: SELECT state FROM alarm.config_projects
ARCHIVED

-- only: postgresql
-- expect: SELECT n.nspname, t.typname FROM pg_type t JOIN pg_namespace n ON n.oid = t.typnamespace WHERE t.typtype = 'e' ORDER BY n.nspname
alarm | state

-- migrate: v13
-- expect: SELECT state FROM config.config_projects
ARCHIVED

-- only: postgresql
-- expect: SELECT n.nspname, t.typname FROM pg_type t JOIN pg_namespace n ON n.oid = t.typnamespace WHERE t.typtype = 'e' ORDER BY n.nspname
alarm | state
config | state

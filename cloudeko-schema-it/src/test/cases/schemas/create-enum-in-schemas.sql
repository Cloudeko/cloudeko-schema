-- Creates an enum in the schema of each table that uses it.
-- databases: postgresql, mariadb, sqlserver
-- migrate: v8
INSERT INTO alarm.projects (id, state) VALUES (1, 'ACTIVE');
INSERT INTO config.projects (id, state) VALUES (1, 'ARCHIVED');
INSERT INTO config.projects (id, state) VALUES (2, 'LOST');
-- error:
-- expect: SELECT a.state, c.state FROM alarm.projects a JOIN config.projects c ON c.id = a.id
ACTIVE | ARCHIVED

-- only: postgresql
-- expect: SELECT n.nspname, t.typname FROM pg_type t JOIN pg_namespace n ON n.oid = t.typnamespace WHERE t.typtype = 'e' ORDER BY n.nspname
alarm | state
config | state

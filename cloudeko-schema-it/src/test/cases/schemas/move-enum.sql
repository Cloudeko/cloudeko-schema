-- Moves the enum of a table with the table, keeps the check that names a value, and adds a value.
-- databases: postgresql, mariadb, sqlserver
-- migrate: v8
INSERT INTO alarm.projects (id, state) VALUES (1, 'ACTIVE');
INSERT INTO config.projects (id, state) VALUES (1, 'ARCHIVED');
-- migrate: v11
INSERT INTO projects (id, state) VALUES (2, 'PAUSED');
INSERT INTO projects (id, state) VALUES (-1, 'ARCHIVED');
-- error:
INSERT INTO monitor.projects (id, state) VALUES (-1, 'ACTIVE');
-- expect: SELECT state FROM projects ORDER BY id
ACTIVE
PAUSED

-- expect: SELECT state FROM monitor.projects ORDER BY id
ACTIVE
ARCHIVED

-- only: postgresql
-- expect: SELECT n.nspname, t.typname FROM pg_type t JOIN pg_namespace n ON n.oid = t.typnamespace WHERE t.typtype = 'e' ORDER BY n.nspname
monitor | state
public | state

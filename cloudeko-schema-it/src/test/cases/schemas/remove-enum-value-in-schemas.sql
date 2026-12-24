-- Refuses a value of an enum that a later migration removes in each schema.
-- databases: postgresql, mariadb, sqlserver
-- migrate: v9
INSERT INTO alarm.projects (id, state) VALUES (1, 'PAUSED');
-- migrate: v10 allow_unsafe
INSERT INTO alarm.projects (id, state) VALUES (2, 'ARCHIVED');
-- error:
INSERT INTO config.projects (id, state) VALUES (1, 'ARCHIVED');
-- error:
-- expect: SELECT state FROM alarm.projects
PAUSED

-- only: postgresql
-- expect: SELECT n.nspname, t.typname FROM pg_type t JOIN pg_namespace n ON n.oid = t.typnamespace WHERE t.typtype = 'e' ORDER BY n.nspname
alarm | state
config | state

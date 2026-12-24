-- Accepts a new value of an enum in each schema that has it.
-- databases: postgresql, mariadb, sqlserver
-- migrate: v8
INSERT INTO alarm.projects (id, state) VALUES (1, 'ARCHIVED');
-- migrate: v9
INSERT INTO alarm.projects (id, state) VALUES (2, 'PAUSED');
INSERT INTO config.projects (id, state) VALUES (1, 'PAUSED');
-- expect: SELECT state FROM alarm.projects ORDER BY id
ARCHIVED
PAUSED

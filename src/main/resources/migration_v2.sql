USE football_management;

-- Run this once for databases created before ban/cancel features were added.
ALTER TABLE players
    ADD COLUMN banned BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE matches
    ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED';

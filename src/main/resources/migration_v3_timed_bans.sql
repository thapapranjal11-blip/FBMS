USE football_management;

ALTER TABLE players
    ADD COLUMN banned_until DATE NULL;

-- Existing permanent bans remain active because banned_until is NULL.

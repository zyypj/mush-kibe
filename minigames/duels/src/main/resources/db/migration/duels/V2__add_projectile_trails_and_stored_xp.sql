ALTER TABLE player_settings ADD COLUMN projectile_trails BOOLEAN NOT NULL DEFAULT TRUE;

CREATE TABLE stored_xp (
    player_id UUID PRIMARY KEY,
    xp BIGINT NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

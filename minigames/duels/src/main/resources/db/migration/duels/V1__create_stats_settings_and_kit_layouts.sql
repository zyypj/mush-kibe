CREATE TABLE player_stats (
    player_id UUID NOT NULL,
    scope VARCHAR(8) NOT NULL,
    target VARCHAR(32) NOT NULL,
    period VARCHAR(16) NOT NULL,
    period_start DATE NOT NULL,
    games BIGINT NOT NULL DEFAULT 0,
    wins BIGINT NOT NULL DEFAULT 0,
    losses BIGINT NOT NULL DEFAULT 0,
    kills BIGINT NOT NULL DEFAULT 0,
    deaths BIGINT NOT NULL DEFAULT 0,
    goals BIGINT NOT NULL DEFAULT 0,
    winstreak BIGINT NOT NULL DEFAULT 0,
    best_winstreak BIGINT NOT NULL DEFAULT 0,
    xp BIGINT NOT NULL DEFAULT 0,
    updated_at TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (player_id, scope, target, period, period_start)
);

CREATE INDEX player_stats_top_idx ON player_stats (scope, target, period, period_start);

CREATE TABLE recorded_matches (
    match_id UUID PRIMARY KEY,
    recorded_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE player_settings (
    player_id UUID PRIMARY KEY,
    chat_family VARCHAR(32) NOT NULL DEFAULT '',
    spectators BOOLEAN NOT NULL DEFAULT TRUE,
    quick_play BOOLEAN NOT NULL DEFAULT TRUE,
    ping_range INTEGER NOT NULL DEFAULT 0,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE kit_layouts (
    player_id UUID NOT NULL,
    kit VARCHAR(32) NOT NULL,
    layout TEXT NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (player_id, kit)
);

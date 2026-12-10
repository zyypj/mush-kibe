CREATE TABLE favourite_maps (
    player_id UUID NOT NULL,
    game VARCHAR(64) NOT NULL,
    arena VARCHAR(64) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (player_id, game, arena)
);

DO $$
BEGIN
    IF to_regclass('bedwars.favourite_maps') IS NOT NULL THEN
        INSERT INTO favourite_maps (player_id, game, arena, created_at)
        SELECT player_id, 'bedwars', arena, created_at FROM bedwars.favourite_maps
        ON CONFLICT DO NOTHING;
    END IF;
END $$;

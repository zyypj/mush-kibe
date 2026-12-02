package br.com.muxe.core.common.playtime.infrastructure.postgres;

import br.com.muxe.core.common.persistence.sql.Column;
import br.com.muxe.core.common.persistence.sql.Select;
import br.com.muxe.core.common.persistence.sql.Sql;
import br.com.muxe.core.common.persistence.sql.Table;
import br.com.muxe.core.common.persistence.sql.Write;
import br.com.muxe.core.common.persistence.sql.type.SqlType;
import br.com.muxe.core.common.playtime.domain.PlaytimeRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public final class PostgresPlaytimeRepository implements PlaytimeRepository {

    private static final Table PLAYTIME = Table.of("core", "player_playtime");
    private static final Column<UUID> PLAYER_ID = PLAYTIME.column("player_id", SqlType.UUID);
    private static final Column<Long> SECONDS = PLAYTIME.column("seconds", SqlType.BIGINT);
    private static final Column<Instant> UPDATED_AT = PLAYTIME.column("updated_at", SqlType.TIMESTAMPTZ);

    private static final Select<Long> FIND = Sql.select(SECONDS).from(PLAYTIME)
        .where(PLAYER_ID.eq())
        .map(row -> row.get(SECONDS))
        .named("playtime.find");

    private static final Write<Void> ADD = Sql.<Void>insertInto(PLAYTIME)
        .as("played")
        .value(PLAYER_ID)
        .value(SECONDS)
        .value(UPDATED_AT)
        .onConflict(PLAYER_ID)
        .doUpdate(SECONDS, "played.seconds + EXCLUDED.seconds")
        .doUpdate(UPDATED_AT)
        .named("playtime.add");

    @Override
    public Duration find(UUID playerId) {
        return Duration.ofSeconds(FIND.first(PLAYER_ID.is(playerId)).orElse(0L));
    }

    @Override
    public void add(UUID playerId, Duration played, Instant at) {
        ADD.execute(PLAYER_ID.is(playerId), SECONDS.is(played.toSeconds()), UPDATED_AT.is(at));
    }
}

package br.com.muxe.core.common.play.infrastructure.postgres;

import br.com.muxe.core.common.persistence.sql.Column;
import br.com.muxe.core.common.persistence.sql.Select;
import br.com.muxe.core.common.persistence.sql.Sql;
import br.com.muxe.core.common.persistence.sql.type.SqlType;
import br.com.muxe.core.common.play.domain.PlayTopEntry;
import br.com.muxe.core.common.play.domain.PlayTopRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class PostgresPlayTopRepository implements PlayTopRepository {

    public static final String BEDWARS = "bedwars";
    public static final String DUELS = "duels";
    public static final String DAILY = "diario";
    public static final String DUELS_MODE_PREFIX = "modo:";
    public static final String DUELS_FAMILY_SCOPE = "familia";
    public static final String DUELS_MODE_SCOPE = "modo";

    private static final Column<String> MODE = Sql.parameter("mode", SqlType.TEXT);
    private static final Column<String> SCOPE = Sql.parameter("scope", SqlType.TEXT);
    private static final Column<String> TARGET = Sql.parameter("target", SqlType.TEXT);
    private static final Column<String> PERIOD = Sql.parameter("period", SqlType.TEXT);
    private static final Column<LocalDate> PERIOD_START = Sql.parameter("period_start", SqlType.DATE);
    private static final Column<Integer> LIMIT = Sql.parameter("limit", SqlType.INTEGER);
    private static final Column<UUID> PLAYER = Sql.parameter("player_id", SqlType.UUID);
    private static final Column<String> NAME = Sql.parameter("name", SqlType.TEXT);
    private static final Column<Long> VALUE = Sql.parameter("value", SqlType.BIGINT);

    private static final Select<PlayTopEntry> BEDWARS_TOP = Sql.query("""
            SELECT s.player_id, COALESCE(a.username, s.player_id::text) AS name, s.winstreak AS value
            FROM bedwars.player_stats s
            LEFT JOIN core.accounts a ON a.id = s.player_id
            WHERE s.mode = ? AND s.period = ? AND s.period_start = ? AND s.winstreak > 0
            ORDER BY s.winstreak DESC, s.player_id
            LIMIT ?
            """)
        .parameters(MODE, PERIOD, PERIOD_START, LIMIT)
        .columns(PLAYER, NAME, VALUE)
        .map(row -> new PlayTopEntry(row.get(PLAYER), row.get(NAME), row.get(VALUE)))
        .named("play.tops.bedwars");

    private static final Select<PlayTopEntry> DUELS_TOP = Sql.query("""
            SELECT s.player_id, COALESCE(a.username, s.player_id::text) AS name, s.winstreak AS value
            FROM duels.player_stats s
            LEFT JOIN core.accounts a ON a.id = s.player_id
            WHERE s.scope = ? AND s.target = ? AND s.period = ? AND s.period_start = ? AND s.winstreak > 0
            ORDER BY s.winstreak DESC, s.player_id
            LIMIT ?
            """)
        .parameters(SCOPE, TARGET, PERIOD, PERIOD_START, LIMIT)
        .columns(PLAYER, NAME, VALUE)
        .map(row -> new PlayTopEntry(row.get(PLAYER), row.get(NAME), row.get(VALUE)))
        .named("play.tops.duels");

    @Override
    public List<PlayTopEntry> dailyWinstreak(String game, String key, LocalDate day, int limit) {
        return switch (game) {
            case BEDWARS -> BEDWARS_TOP.list(MODE.is(key), PERIOD.is(DAILY), PERIOD_START.is(day), LIMIT.is(limit));
            case DUELS -> {
                boolean mode = key.startsWith(DUELS_MODE_PREFIX);
                yield DUELS_TOP.list(SCOPE.is(mode ? DUELS_MODE_SCOPE : DUELS_FAMILY_SCOPE), TARGET.is(mode ? key.substring(DUELS_MODE_PREFIX.length()) : key),
                    PERIOD.is(DAILY), PERIOD_START.is(day), LIMIT.is(limit));
            }
            default -> List.of();
        };
    }
}

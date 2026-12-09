package br.com.muxe.core.common.stats.infrastructure.postgres;

import br.com.muxe.core.common.persistence.sql.Column;
import br.com.muxe.core.common.persistence.sql.Select;
import br.com.muxe.core.common.persistence.sql.Sql;
import br.com.muxe.core.common.persistence.sql.Table;
import br.com.muxe.core.common.persistence.sql.type.SqlType;
import br.com.muxe.core.common.stats.domain.DuelsCounters;
import br.com.muxe.core.common.stats.domain.DuelsTotals;
import br.com.muxe.core.common.stats.domain.DuelsTotalsRepository;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PostgresDuelsTotalsRepository implements DuelsTotalsRepository {

    public static final String FAMILY_SCOPE = "familia";
    public static final String MODE_SCOPE = "modo";
    public static final String TOTAL_PERIOD = "total";
    public static final LocalDate TOTAL_START = LocalDate.of(1970, 1, 1);

    private static final Table STATS = Table.of("duels", "player_stats");
    private static final Column<UUID> PLAYER_ID = STATS.column("player_id", SqlType.UUID);
    private static final Column<String> SCOPE = STATS.column("scope", SqlType.TEXT);
    private static final Column<String> TARGET = STATS.column("target", SqlType.TEXT);
    private static final Column<String> PERIOD = STATS.column("period", SqlType.TEXT);
    private static final Column<LocalDate> PERIOD_START = STATS.column("period_start", SqlType.DATE);
    private static final Column<Long> GAMES = STATS.column("games", SqlType.BIGINT);
    private static final Column<Long> WINS = STATS.column("wins", SqlType.BIGINT);
    private static final Column<Long> LOSSES = STATS.column("losses", SqlType.BIGINT);
    private static final Column<Long> KILLS = STATS.column("kills", SqlType.BIGINT);
    private static final Column<Long> DEATHS = STATS.column("deaths", SqlType.BIGINT);
    private static final Column<Long> GOALS = STATS.column("goals", SqlType.BIGINT);
    private static final Column<Long> WINSTREAK = STATS.column("winstreak", SqlType.BIGINT);
    private static final Column<Long> BEST_WINSTREAK = STATS.column("best_winstreak", SqlType.BIGINT);
    private static final Column<Long> XP = STATS.column("xp", SqlType.BIGINT);

    private static final Select<Row> FIND = Sql.select(SCOPE, TARGET, GAMES, WINS, LOSSES, KILLS, DEATHS, GOALS, WINSTREAK, BEST_WINSTREAK, XP).from(STATS)
        .where(PLAYER_ID.eq().and(PERIOD.eq()).and(PERIOD_START.eq()))
        .map(row -> new Row(row.get(SCOPE), row.get(TARGET), new DuelsCounters(row.get(GAMES), row.get(WINS), row.get(LOSSES), row.get(KILLS),
            row.get(DEATHS), row.get(GOALS), row.get(WINSTREAK), row.get(BEST_WINSTREAK), row.get(XP))))
        .named("stats.duels.totals");

    @Override
    public DuelsTotals totals(UUID playerId) {
        Map<String, DuelsCounters> families = new HashMap<>();
        Map<String, DuelsCounters> modes = new HashMap<>();
        for (Row row : FIND.list(PLAYER_ID.is(playerId), PERIOD.is(TOTAL_PERIOD), PERIOD_START.is(TOTAL_START))) {
            if (FAMILY_SCOPE.equals(row.scope())) {
                families.put(row.target(), row.counters());
            } else if (MODE_SCOPE.equals(row.scope())) {
                modes.put(row.target(), row.counters());
            }
        }
        return new DuelsTotals(families, modes);
    }

    private record Row(String scope, String target, DuelsCounters counters) {
    }
}

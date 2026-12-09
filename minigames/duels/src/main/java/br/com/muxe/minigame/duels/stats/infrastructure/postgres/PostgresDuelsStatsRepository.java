package br.com.muxe.minigame.duels.stats.infrastructure.postgres;

import br.com.muxe.core.common.persistence.sql.Column;
import br.com.muxe.core.common.persistence.sql.InsertBuilder;
import br.com.muxe.core.common.persistence.sql.Row;
import br.com.muxe.core.common.persistence.sql.Select;
import br.com.muxe.core.common.persistence.sql.Sql;
import br.com.muxe.core.common.persistence.sql.Table;
import br.com.muxe.core.common.persistence.sql.Write;
import br.com.muxe.core.common.persistence.sql.type.SqlType;
import br.com.muxe.minigame.duels.stats.domain.DuelCounters;
import br.com.muxe.minigame.duels.stats.domain.DuelOutcome;
import br.com.muxe.minigame.duels.stats.domain.DuelStats;
import br.com.muxe.minigame.duels.stats.domain.DuelsStatsRepository;
import br.com.muxe.minigame.duels.stats.domain.StatsPeriod;
import br.com.muxe.minigame.duels.stats.domain.StatsScope;
import br.com.muxe.minigame.duels.stats.domain.StatsSlot;
import br.com.muxe.minigame.duels.stats.domain.TopCategory;
import br.com.muxe.minigame.duels.stats.domain.TopEntry;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.ToLongFunction;

public final class PostgresDuelsStatsRepository implements DuelsStatsRepository {

    private static final String STREAK = "CASE WHEN EXCLUDED.wins > 0 THEN s.winstreak + 1 WHEN EXCLUDED.losses > 0 THEN 0 ELSE s.winstreak END";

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
    private static final Column<Instant> UPDATED_AT = STATS.column("updated_at", SqlType.TIMESTAMPTZ);

    private static final List<Counter> COUNTERS = List.of(
        new Counter(GAMES, DuelCounters::games),
        new Counter(WINS, DuelCounters::wins),
        new Counter(LOSSES, DuelCounters::losses),
        new Counter(KILLS, DuelCounters::kills),
        new Counter(DEATHS, DuelCounters::deaths),
        new Counter(GOALS, DuelCounters::goals),
        new Counter(WINSTREAK, DuelCounters::winstreak),
        new Counter(BEST_WINSTREAK, DuelCounters::bestWinstreak),
        new Counter(XP, DuelCounters::xp)
    );

    private static final List<Column<Long>> SUMMED = List.of(GAMES, WINS, LOSSES, KILLS, DEATHS, GOALS, XP);

    private static final Table RECORDED = Table.of("duels", "recorded_matches");
    private static final Column<UUID> MATCH_ID = RECORDED.column("match_id", SqlType.UUID);
    private static final Column<Instant> RECORDED_AT = RECORDED.column("recorded_at", SqlType.TIMESTAMPTZ);

    private static final Table STORED = Table.of("duels", "stored_xp");
    private static final Column<UUID> STORED_PLAYER = STORED.column("player_id", SqlType.UUID);
    private static final Column<Long> STORED_XP = STORED.column("xp", SqlType.BIGINT);
    private static final Column<Instant> STORED_AT = STORED.column("updated_at", SqlType.TIMESTAMPTZ);

    private static final Column<Integer> LIMIT = Sql.parameter("limit", SqlType.INTEGER);
    private static final Column<UUID> TOP_PLAYER = Sql.parameter("player_id", SqlType.UUID);
    private static final Column<String> TOP_NAME = Sql.parameter("name", SqlType.TEXT);
    private static final Column<Long> TOP_VALUE = Sql.parameter("value", SqlType.BIGINT);

    private static final String TOP = """
        SELECT s.player_id, COALESCE(a.username, s.player_id::text) AS name, s.%1$s AS value
        FROM duels.player_stats s
        LEFT JOIN core.accounts a ON a.id = s.player_id
        WHERE s.scope = ? AND s.target = ? AND s.period = ? AND s.period_start = ? AND s.%1$s > 0
        ORDER BY s.%1$s DESC, s.player_id
        LIMIT ?
        """;

    private static final Write<Recorded> RECORD = record();

    private static final Write<Void> CLAIM = Sql.<Void>insertInto(RECORDED)
        .value(MATCH_ID)
        .value(RECORDED_AT)
        .onConflict(MATCH_ID).doNothing()
        .named("duels.stats.claim_match");

    private static final Write<EarnedXp> ADD_XP = Sql.<EarnedXp>insertInto(STATS)
        .as("s")
        .value(PLAYER_ID, EarnedXp::playerId)
        .value(SCOPE, earned -> earned.slot().scope().id())
        .value(TARGET, earned -> earned.slot().target())
        .value(PERIOD, earned -> earned.slot().period().id())
        .value(PERIOD_START, earned -> earned.slot().start())
        .value(XP, EarnedXp::xp)
        .value(UPDATED_AT, EarnedXp::at)
        .onConflict(PLAYER_ID, SCOPE, TARGET, PERIOD, PERIOD_START)
        .doUpdate(XP, "s.xp + EXCLUDED.xp")
        .doUpdate(UPDATED_AT)
        .named("duels.stats.add_xp");

    private static final Select<Scoped> FIND_STATS = Sql.select(columns()).from(STATS)
        .where(PLAYER_ID.eq().and(PERIOD.eq()).and(PERIOD_START.eq()))
        .map(row -> new Scoped(row.get(SCOPE), row.get(TARGET), counters(row)))
        .named("duels.stats.find");

    private static final Select<Long> FIND_STORED = Sql.select(STORED_XP).from(STORED)
        .where(STORED_PLAYER.eq())
        .map(row -> row.get(STORED_XP))
        .named("duels.stored_xp.find");

    private static final Select<Long> LOCK_STORED = Sql.query("SELECT xp FROM duels.stored_xp WHERE player_id = ? FOR UPDATE")
        .parameters(STORED_PLAYER)
        .columns(STORED_XP)
        .map(row -> row.get(STORED_XP))
        .named("duels.stored_xp.lock");

    private static final Write<Void> STORE = Sql.<Void>insertInto(STORED)
        .as("s")
        .value(STORED_PLAYER)
        .value(STORED_XP)
        .value(STORED_AT)
        .onConflict(STORED_PLAYER)
        .doUpdate(STORED_XP, "s.xp + EXCLUDED.xp")
        .doUpdate(STORED_AT)
        .named("duels.stored_xp.store");

    private static final Write<Void> CLEAR_STORED = Sql.deleteFrom(STORED)
        .where(STORED_PLAYER.eq())
        .named("duels.stored_xp.clear");

    private static final Map<TopCategory, Select<TopEntry>> TOPS = tops();

    @Override
    public boolean claimMatch(UUID matchId, Instant at) {
        return CLAIM.execute(MATCH_ID.is(matchId), RECORDED_AT.is(at)) == 1;
    }

    @Override
    public void record(DuelOutcome outcome, Instant at, ZoneId zone) {
        DuelCounters added = DuelCounters.ZERO.plus(outcome);
        RECORD.batch(StatsSlot.touchedBy(outcome, at, zone).stream().map(slot -> new Recorded(outcome.playerId(), slot, added, at)).toList());
    }

    @Override
    public void addXp(UUID playerId, String family, long xp, Instant at, ZoneId zone) {
        ADD_XP.batch(StatsSlot.xpFor(family, at, zone).stream().map(slot -> new EarnedXp(playerId, slot, xp, at)).toList());
    }

    @Override
    public DuelStats stats(UUID playerId, StatsPeriod period, LocalDate start) {
        Map<String, DuelCounters> families = new HashMap<>();
        Map<String, DuelCounters> modes = new HashMap<>();
        for (Scoped scoped : FIND_STATS.list(PLAYER_ID.is(playerId), PERIOD.is(period.id()), PERIOD_START.is(start))) {
            if (StatsScope.FAMILY.id().equals(scoped.scope())) {
                families.put(scoped.target(), scoped.counters());
            } else if (StatsScope.MODE.id().equals(scoped.scope())) {
                modes.put(scoped.target(), scoped.counters());
            }
        }
        return new DuelStats(families, modes);
    }

    @Override
    public long storedXp(UUID playerId) {
        return FIND_STORED.first(STORED_PLAYER.is(playerId)).orElse(0L);
    }

    @Override
    public void storeXp(UUID playerId, long xp, Instant at) {
        STORE.execute(STORED_PLAYER.is(playerId), STORED_XP.is(xp), STORED_AT.is(at));
    }

    @Override
    public long takeStoredXp(UUID playerId) {
        long stored = LOCK_STORED.first(STORED_PLAYER.is(playerId)).orElse(0L);
        if (stored > 0) {
            CLEAR_STORED.execute(STORED_PLAYER.is(playerId));
        }
        return stored;
    }

    @Override
    public List<TopEntry> top(TopCategory category, StatsScope scope, String target, StatsPeriod period, LocalDate start, int limit) {
        List<TopEntry> found = TOPS.get(category).list(
            SCOPE.is(scope.id()),
            TARGET.is(target),
            PERIOD.is(period.id()),
            PERIOD_START.is(start),
            LIMIT.is(limit)
        );
        List<TopEntry> ranked = new ArrayList<>(found.size());
        for (TopEntry entry : found) {
            ranked.add(new TopEntry(ranked.size() + 1, entry.playerId(), entry.name(), entry.value()));
        }
        return List.copyOf(ranked);
    }

    private static Write<Recorded> record() {
        InsertBuilder<Recorded> insert = Sql.<Recorded>insertInto(STATS)
            .as("s")
            .value(PLAYER_ID, Recorded::playerId)
            .value(SCOPE, recorded -> recorded.slot().scope().id())
            .value(TARGET, recorded -> recorded.slot().target())
            .value(PERIOD, recorded -> recorded.slot().period().id())
            .value(PERIOD_START, recorded -> recorded.slot().start());
        for (Counter counter : COUNTERS) {
            insert.value(counter.column(), recorded -> counter.value().applyAsLong(recorded.added()));
        }
        insert.value(UPDATED_AT, Recorded::at).onConflict(PLAYER_ID, SCOPE, TARGET, PERIOD, PERIOD_START);
        for (Column<Long> summed : SUMMED) {
            insert.doUpdate(summed, "s." + summed.name() + " + EXCLUDED." + summed.name());
        }
        return insert
            .doUpdate(WINSTREAK, STREAK)
            .doUpdate(BEST_WINSTREAK, "GREATEST(s.best_winstreak, " + STREAK + ")")
            .doUpdate(UPDATED_AT)
            .named("duels.stats.record");
    }

    private static Map<TopCategory, Select<TopEntry>> tops() {
        Map<TopCategory, Select<TopEntry>> tops = new EnumMap<>(TopCategory.class);
        for (TopCategory category : TopCategory.values()) {
            Column<Long> ranked = switch (category) {
                case WINS -> WINS;
                case WINSTREAK -> WINSTREAK;
                case LEVEL -> XP;
            };
            tops.put(category, Sql.query(TOP.formatted(ranked.name()))
                .parameters(SCOPE, TARGET, PERIOD, PERIOD_START, LIMIT)
                .columns(TOP_PLAYER, TOP_NAME, TOP_VALUE)
                .map(row -> new TopEntry(1, row.get(TOP_PLAYER), row.get(TOP_NAME), row.get(TOP_VALUE)))
                .named("duels.stats.top." + category.id()));
        }
        return Collections.unmodifiableMap(tops);
    }

    private static List<Column<?>> columns() {
        List<Column<?>> columns = new ArrayList<>(List.of(SCOPE, TARGET));
        COUNTERS.forEach(counter -> columns.add(counter.column()));
        return columns;
    }

    private static DuelCounters counters(Row row) throws SQLException {
        long[] values = new long[COUNTERS.size()];
        for (int index = 0; index < values.length; index++) {
            values[index] = row.get(COUNTERS.get(index).column());
        }
        return new DuelCounters(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7], values[8]);
    }

    private record Counter(Column<Long> column, ToLongFunction<DuelCounters> value) {
    }

    private record Recorded(UUID playerId, StatsSlot slot, DuelCounters added, Instant at) {
    }

    private record EarnedXp(UUID playerId, StatsSlot slot, long xp, Instant at) {
    }

    private record Scoped(String scope, String target, DuelCounters counters) {
    }
}

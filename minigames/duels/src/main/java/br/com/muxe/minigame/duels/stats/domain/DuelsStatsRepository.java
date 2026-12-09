package br.com.muxe.minigame.duels.stats.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

public interface DuelsStatsRepository {

    boolean claimMatch(UUID matchId, Instant at);

    void record(DuelOutcome outcome, Instant at, ZoneId zone);

    void addXp(UUID playerId, String family, long xp, Instant at, ZoneId zone);

    DuelStats stats(UUID playerId, StatsPeriod period, LocalDate start);

    long storedXp(UUID playerId);

    void storeXp(UUID playerId, long xp, Instant at);

    long takeStoredXp(UUID playerId);

    List<TopEntry> top(TopCategory category, StatsScope scope, String target, StatsPeriod period, LocalDate start, int limit);
}

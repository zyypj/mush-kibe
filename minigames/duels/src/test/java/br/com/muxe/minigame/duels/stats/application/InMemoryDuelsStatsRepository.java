package br.com.muxe.minigame.duels.stats.application;

import br.com.muxe.minigame.duels.stats.domain.DuelOutcome;
import br.com.muxe.minigame.duels.stats.domain.DuelStats;
import br.com.muxe.minigame.duels.stats.domain.DuelsStatsRepository;
import br.com.muxe.minigame.duels.stats.domain.StatsPeriod;
import br.com.muxe.minigame.duels.stats.domain.StatsScope;
import br.com.muxe.minigame.duels.stats.domain.TopCategory;
import br.com.muxe.minigame.duels.stats.domain.TopEntry;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class InMemoryDuelsStatsRepository implements DuelsStatsRepository {

    public final Map<UUID, Map<String, Long>> familyXp = new HashMap<>();
    public final Map<UUID, Long> stored = new HashMap<>();

    @Override
    public boolean claimMatch(UUID matchId, Instant at) {
        return true;
    }

    @Override
    public void record(DuelOutcome outcome, Instant at, ZoneId zone) {
    }

    @Override
    public void addXp(UUID playerId, String family, long xp, Instant at, ZoneId zone) {
        familyXp.computeIfAbsent(playerId, ignored -> new HashMap<>()).merge(family, xp, Long::sum);
    }

    @Override
    public DuelStats stats(UUID playerId, StatsPeriod period, LocalDate start) {
        return DuelStats.EMPTY;
    }

    @Override
    public long storedXp(UUID playerId) {
        return stored.getOrDefault(playerId, 0L);
    }

    @Override
    public void storeXp(UUID playerId, long xp, Instant at) {
        stored.merge(playerId, xp, Long::sum);
    }

    @Override
    public long takeStoredXp(UUID playerId) {
        Long taken = stored.remove(playerId);
        return taken == null ? 0 : taken;
    }

    @Override
    public List<TopEntry> top(TopCategory category, StatsScope scope, String target, StatsPeriod period, LocalDate start, int limit) {
        return List.of();
    }
}

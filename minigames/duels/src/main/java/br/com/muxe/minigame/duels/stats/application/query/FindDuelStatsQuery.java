package br.com.muxe.minigame.duels.stats.application.query;

import br.com.muxe.core.common.cqrs.query.Query;
import br.com.muxe.minigame.duels.stats.domain.DuelStats;
import br.com.muxe.minigame.duels.stats.domain.StatsPeriod;
import java.util.Objects;
import java.util.UUID;

public record FindDuelStatsQuery(UUID playerId, StatsPeriod period) implements Query<DuelStats> {

    public FindDuelStatsQuery {
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(period, "period");
    }

    public FindDuelStatsQuery(UUID playerId) {
        this(playerId, StatsPeriod.TOTAL);
    }
}

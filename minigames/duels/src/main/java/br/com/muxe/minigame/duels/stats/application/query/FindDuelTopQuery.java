package br.com.muxe.minigame.duels.stats.application.query;

import br.com.muxe.core.common.cqrs.query.Query;
import br.com.muxe.minigame.duels.stats.domain.StatsPeriod;
import br.com.muxe.minigame.duels.stats.domain.StatsScope;
import br.com.muxe.minigame.duels.stats.domain.TopCategory;
import br.com.muxe.minigame.duels.stats.domain.TopEntry;
import java.util.List;
import java.util.Objects;

public record FindDuelTopQuery(TopCategory category, StatsScope scope, String target, StatsPeriod period, int limit) implements Query<List<TopEntry>> {

    public FindDuelTopQuery {
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(scope, "scope");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(period, "period");
        if (limit <= 0) {
            throw new IllegalArgumentException("The top needs a positive limit");
        }
    }

    public static FindDuelTopQuery family(TopCategory category, String family, StatsPeriod period, int limit) {
        return new FindDuelTopQuery(category, StatsScope.FAMILY, family, period, limit);
    }

    public static FindDuelTopQuery mode(TopCategory category, String mode, StatsPeriod period, int limit) {
        return new FindDuelTopQuery(category, StatsScope.MODE, mode, period, limit);
    }
}

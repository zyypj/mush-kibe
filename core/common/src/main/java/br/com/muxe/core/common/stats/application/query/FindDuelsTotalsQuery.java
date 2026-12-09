package br.com.muxe.core.common.stats.application.query;

import br.com.muxe.core.common.cqrs.query.Query;
import br.com.muxe.core.common.stats.domain.DuelsTotals;
import java.util.Objects;
import java.util.UUID;

public record FindDuelsTotalsQuery(UUID playerId) implements Query<DuelsTotals> {

    public FindDuelsTotalsQuery {
        Objects.requireNonNull(playerId, "playerId");
    }
}

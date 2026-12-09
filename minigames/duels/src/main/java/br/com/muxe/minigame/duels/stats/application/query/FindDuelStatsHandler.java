package br.com.muxe.minigame.duels.stats.application.query;

import br.com.muxe.core.common.cqrs.query.QueryHandler;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.minigame.duels.stats.domain.DuelStats;
import br.com.muxe.minigame.duels.stats.domain.DuelsStatsRepository;
import java.time.Clock;
import java.time.ZoneId;

public final class FindDuelStatsHandler implements QueryHandler<FindDuelStatsQuery, DuelStats> {

    private final DuelsStatsRepository stats;
    private final Transactions transactions;
    private final Clock clock;
    private final ZoneId zone;

    public FindDuelStatsHandler(DuelsStatsRepository stats, Transactions transactions, Clock clock, ZoneId zone) {
        this.stats = stats;
        this.transactions = transactions;
        this.clock = clock;
        this.zone = zone;
    }

    @Override
    public DuelStats handle(FindDuelStatsQuery query) {
        return transactions.readOnly("duels.stats.find", () -> stats.stats(query.playerId(), query.period(), query.period().start(clock.instant(), zone))
            .withStoredXp(stats.storedXp(query.playerId())));
    }
}

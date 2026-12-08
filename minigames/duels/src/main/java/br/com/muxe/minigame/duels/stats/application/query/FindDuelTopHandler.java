package br.com.muxe.minigame.duels.stats.application.query;

import br.com.muxe.core.common.cqrs.query.QueryHandler;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.minigame.duels.stats.domain.DuelsStatsRepository;
import br.com.muxe.minigame.duels.stats.domain.TopEntry;
import java.time.Clock;
import java.time.ZoneId;
import java.util.List;

public final class FindDuelTopHandler implements QueryHandler<FindDuelTopQuery, List<TopEntry>> {

    private final DuelsStatsRepository stats;
    private final Transactions transactions;
    private final Clock clock;
    private final ZoneId zone;

    public FindDuelTopHandler(DuelsStatsRepository stats, Transactions transactions, Clock clock, ZoneId zone) {
        this.stats = stats;
        this.transactions = transactions;
        this.clock = clock;
        this.zone = zone;
    }

    @Override
    public List<TopEntry> handle(FindDuelTopQuery query) {
        return transactions.readOnly("duels.stats.top",
            () -> stats.top(query.category(), query.scope(), query.target(), query.period(), query.period().start(clock.instant(), zone), query.limit()));
    }
}

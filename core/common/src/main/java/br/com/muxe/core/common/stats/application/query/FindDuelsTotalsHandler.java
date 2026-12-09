package br.com.muxe.core.common.stats.application.query;

import br.com.muxe.core.common.cqrs.query.QueryHandler;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.core.common.stats.domain.DuelsTotals;
import br.com.muxe.core.common.stats.domain.DuelsTotalsRepository;

public final class FindDuelsTotalsHandler implements QueryHandler<FindDuelsTotalsQuery, DuelsTotals> {

    private final DuelsTotalsRepository totals;
    private final Transactions transactions;

    public FindDuelsTotalsHandler(DuelsTotalsRepository totals, Transactions transactions) {
        this.totals = totals;
        this.transactions = transactions;
    }

    @Override
    public DuelsTotals handle(FindDuelsTotalsQuery query) {
        return transactions.readOnly("stats.duels.totals", () -> totals.totals(query.playerId()));
    }
}

package br.com.muxe.core.common.stats;

import br.com.muxe.core.common.cqrs.query.QueryBus;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.core.common.stats.application.query.FindBedWarsTotalsHandler;
import br.com.muxe.core.common.stats.application.query.FindBedWarsTotalsQuery;
import br.com.muxe.core.common.stats.application.query.FindDuelsTotalsHandler;
import br.com.muxe.core.common.stats.application.query.FindDuelsTotalsQuery;
import br.com.muxe.core.common.stats.domain.BedWarsTotalsRepository;
import br.com.muxe.core.common.stats.domain.DuelsTotalsRepository;

public final class StatsModule {

    private StatsModule() {
    }

    public static void register(QueryBus queries, BedWarsTotalsRepository totals, DuelsTotalsRepository duels, Transactions transactions) {
        queries.register(FindBedWarsTotalsQuery.class, new FindBedWarsTotalsHandler(totals, transactions));
        queries.register(FindDuelsTotalsQuery.class, new FindDuelsTotalsHandler(duels, transactions));
    }
}

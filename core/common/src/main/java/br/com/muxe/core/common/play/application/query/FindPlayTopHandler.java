package br.com.muxe.core.common.play.application.query;

import br.com.muxe.core.common.cqrs.query.QueryHandler;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.core.common.play.domain.PlayTopEntry;
import br.com.muxe.core.common.play.domain.PlayTopRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

public final class FindPlayTopHandler implements QueryHandler<FindPlayTopQuery, List<PlayTopEntry>> {

    private final PlayTopRepository tops;
    private final Transactions transactions;
    private final Clock clock;
    private final ZoneId zone;

    public FindPlayTopHandler(PlayTopRepository tops, Transactions transactions, Clock clock, ZoneId zone) {
        this.tops = tops;
        this.transactions = transactions;
        this.clock = clock;
        this.zone = zone;
    }

    @Override
    public List<PlayTopEntry> handle(FindPlayTopQuery query) {
        LocalDate today = LocalDate.ofInstant(clock.instant(), zone);
        return transactions.readOnly("play.tops.find", () -> tops.dailyWinstreak(query.game(), query.key(), today, query.limit()));
    }
}

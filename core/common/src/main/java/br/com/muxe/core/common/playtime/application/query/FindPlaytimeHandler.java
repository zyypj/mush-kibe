package br.com.muxe.core.common.playtime.application.query;

import br.com.muxe.core.common.cqrs.query.QueryHandler;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.core.common.playtime.domain.PlaytimeRepository;
import java.time.Duration;

public final class FindPlaytimeHandler implements QueryHandler<FindPlaytimeQuery, Duration> {

    private final PlaytimeRepository playtime;
    private final Transactions transactions;

    public FindPlaytimeHandler(PlaytimeRepository playtime, Transactions transactions) {
        this.playtime = playtime;
        this.transactions = transactions;
    }

    @Override
    public Duration handle(FindPlaytimeQuery query) {
        return transactions.readOnly("playtime.find", () -> playtime.find(query.playerId()));
    }
}

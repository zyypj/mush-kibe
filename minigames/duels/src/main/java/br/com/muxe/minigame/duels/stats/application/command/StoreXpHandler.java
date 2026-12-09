package br.com.muxe.minigame.duels.stats.application.command;

import br.com.muxe.core.common.cqrs.command.CommandHandler;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.core.common.result.Result;
import br.com.muxe.minigame.duels.stats.domain.DuelsStatsRepository;
import java.time.Clock;

public final class StoreXpHandler implements CommandHandler<StoreXpCommand, Result<Void>> {

    private final DuelsStatsRepository stats;
    private final Transactions transactions;
    private final Clock clock;

    public StoreXpHandler(DuelsStatsRepository stats, Transactions transactions, Clock clock) {
        this.stats = stats;
        this.transactions = transactions;
        this.clock = clock;
    }

    @Override
    public Result<Void> handle(StoreXpCommand command) {
        return transactions.inTransaction("duels.stats.store_xp", () -> {
            stats.storeXp(command.playerId(), command.xp(), clock.instant());
            return Result.success();
        });
    }
}

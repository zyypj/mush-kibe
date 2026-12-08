package br.com.muxe.minigame.duels.stats.application.command;

import br.com.muxe.core.common.cqrs.command.CommandHandler;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.core.common.result.Result;
import br.com.muxe.minigame.duels.stats.domain.DuelsStatsRepository;
import java.time.Clock;
import java.time.ZoneId;

public final class AddFamilyXpHandler implements CommandHandler<AddFamilyXpCommand, Result<Void>> {

    private final DuelsStatsRepository stats;
    private final Transactions transactions;
    private final Clock clock;
    private final ZoneId zone;

    public AddFamilyXpHandler(DuelsStatsRepository stats, Transactions transactions, Clock clock, ZoneId zone) {
        this.stats = stats;
        this.transactions = transactions;
        this.clock = clock;
        this.zone = zone;
    }

    @Override
    public Result<Void> handle(AddFamilyXpCommand command) {
        return transactions.inTransaction("duels.stats.add_xp", () -> {
            stats.addXp(command.playerId(), command.family(), command.xp(), clock.instant(), zone);
            return Result.success();
        });
    }
}

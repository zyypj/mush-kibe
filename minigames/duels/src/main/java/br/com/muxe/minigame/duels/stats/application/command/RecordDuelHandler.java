package br.com.muxe.minigame.duels.stats.application.command;

import br.com.muxe.core.common.cqrs.command.CommandHandler;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.core.common.result.Result;
import br.com.muxe.minigame.duels.stats.domain.DuelOutcome;
import br.com.muxe.minigame.duels.stats.domain.DuelsStatsRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

public final class RecordDuelHandler implements CommandHandler<RecordDuelCommand, Result<Void>> {

    private final DuelsStatsRepository stats;
    private final Transactions transactions;
    private final Clock clock;
    private final ZoneId zone;

    public RecordDuelHandler(DuelsStatsRepository stats, Transactions transactions, Clock clock, ZoneId zone) {
        this.stats = stats;
        this.transactions = transactions;
        this.clock = clock;
        this.zone = zone;
    }

    @Override
    public Result<Void> handle(RecordDuelCommand command) {
        Instant at = clock.instant();
        return transactions.inTransaction("duels.stats.record", () -> {
            if (!stats.claimMatch(command.matchId(), at)) {
                return Result.success();
            }
            for (DuelOutcome outcome : command.outcomes()) {
                stats.record(outcome, at, zone);
            }
            return Result.success();
        });
    }
}

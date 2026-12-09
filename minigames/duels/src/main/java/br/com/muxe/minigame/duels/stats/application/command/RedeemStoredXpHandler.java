package br.com.muxe.minigame.duels.stats.application.command;

import br.com.muxe.core.common.cqrs.command.CommandHandler;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.core.common.result.Result;
import br.com.muxe.minigame.duels.stats.domain.DuelsStatsRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

public final class RedeemStoredXpHandler implements CommandHandler<RedeemStoredXpCommand, Result<Long>> {

    private final DuelsStatsRepository stats;
    private final Transactions transactions;
    private final Clock clock;
    private final ZoneId zone;

    public RedeemStoredXpHandler(DuelsStatsRepository stats, Transactions transactions, Clock clock, ZoneId zone) {
        this.stats = stats;
        this.transactions = transactions;
        this.clock = clock;
        this.zone = zone;
    }

    @Override
    public Result<Long> handle(RedeemStoredXpCommand command) {
        return transactions.inTransaction("duels.stats.redeem_xp", () -> {
            Instant now = clock.instant();
            long taken = stats.takeStoredXp(command.playerId());
            if (taken <= 0) {
                return Result.failure(RedeemStoredXpCommand.NOTHING_STORED, "There is no stored XP to redeem");
            }
            stats.addXp(command.playerId(), command.family(), taken, now, zone);
            return Result.success(taken);
        });
    }
}

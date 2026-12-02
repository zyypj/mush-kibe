package br.com.muxe.core.common.playtime.application.command;

import br.com.muxe.core.common.cqrs.command.CommandHandler;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.core.common.playtime.domain.PlaytimeRepository;
import br.com.muxe.core.common.result.Result;
import java.time.Clock;
import java.time.Duration;

public final class AddPlaytimeHandler implements CommandHandler<AddPlaytimeCommand, Result<Void>> {

    private final PlaytimeRepository playtime;
    private final Transactions transactions;
    private final Clock clock;

    public AddPlaytimeHandler(PlaytimeRepository playtime, Transactions transactions, Clock clock) {
        this.playtime = playtime;
        this.transactions = transactions;
        this.clock = clock;
    }

    @Override
    public Result<Void> handle(AddPlaytimeCommand command) {
        Duration whole = Duration.ofSeconds(command.played().toSeconds());
        if (whole.isNegative() || whole.isZero()) {
            return Result.success();
        }
        return transactions.inTransaction("playtime.add", () -> {
            playtime.add(command.playerId(), whole, clock.instant());
            return Result.success();
        });
    }
}

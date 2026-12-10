package br.com.muxe.core.common.play.application.command;

import br.com.muxe.core.common.cqrs.command.CommandHandler;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.core.common.play.domain.FavouriteMapRepository;
import br.com.muxe.core.common.result.Result;
import java.time.Clock;

public final class ToggleFavouriteMapHandler implements CommandHandler<ToggleFavouriteMapCommand, Result<Boolean>> {

    private final FavouriteMapRepository favourites;
    private final Transactions transactions;
    private final Clock clock;

    public ToggleFavouriteMapHandler(FavouriteMapRepository favourites, Transactions transactions, Clock clock) {
        this.favourites = favourites;
        this.transactions = transactions;
        this.clock = clock;
    }

    @Override
    public Result<Boolean> handle(ToggleFavouriteMapCommand command) {
        return transactions.inTransaction("play.favourites.toggle",
            () -> Result.success(favourites.toggle(command.playerId(), command.game(), command.arena(), clock.instant())));
    }
}

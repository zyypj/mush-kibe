package br.com.muxe.core.common.play;

import br.com.muxe.core.common.cqrs.command.CommandBus;
import br.com.muxe.core.common.cqrs.query.QueryBus;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.core.common.play.application.command.ToggleFavouriteMapCommand;
import br.com.muxe.core.common.play.application.command.ToggleFavouriteMapHandler;
import br.com.muxe.core.common.play.application.query.FindFavouriteMapsHandler;
import br.com.muxe.core.common.play.application.query.FindFavouriteMapsQuery;
import br.com.muxe.core.common.play.application.query.FindPlayTopHandler;
import br.com.muxe.core.common.play.application.query.FindPlayTopQuery;
import br.com.muxe.core.common.play.domain.FavouriteMapRepository;
import br.com.muxe.core.common.play.domain.PlayTopRepository;
import java.time.Clock;
import java.time.ZoneId;

public final class PlayModule {

    public static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");

    private PlayModule() {
    }

    public static void register(CommandBus commands, QueryBus queries, FavouriteMapRepository favourites, PlayTopRepository tops, Transactions transactions,
                                Clock clock) {
        commands.register(ToggleFavouriteMapCommand.class, new ToggleFavouriteMapHandler(favourites, transactions, clock));
        queries.register(FindFavouriteMapsQuery.class, new FindFavouriteMapsHandler(favourites, transactions));
        queries.register(FindPlayTopQuery.class, new FindPlayTopHandler(tops, transactions, clock, ZONE));
    }
}

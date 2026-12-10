package br.com.muxe.core.common.play.application.query;

import br.com.muxe.core.common.cqrs.query.QueryHandler;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.core.common.play.domain.FavouriteMapRepository;
import java.util.Set;

public final class FindFavouriteMapsHandler implements QueryHandler<FindFavouriteMapsQuery, Set<String>> {

    private final FavouriteMapRepository favourites;
    private final Transactions transactions;

    public FindFavouriteMapsHandler(FavouriteMapRepository favourites, Transactions transactions) {
        this.favourites = favourites;
        this.transactions = transactions;
    }

    @Override
    public Set<String> handle(FindFavouriteMapsQuery query) {
        return transactions.readOnly("play.favourites.find", () -> favourites.favourites(query.playerId(), query.game()));
    }
}

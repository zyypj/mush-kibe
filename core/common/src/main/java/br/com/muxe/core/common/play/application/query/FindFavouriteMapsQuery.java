package br.com.muxe.core.common.play.application.query;

import br.com.muxe.core.common.cqrs.query.Query;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public record FindFavouriteMapsQuery(UUID playerId, String game) implements Query<Set<String>> {

    public FindFavouriteMapsQuery {
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(game, "game");
    }
}

package br.com.muxe.core.common.play.domain;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public interface FavouriteMapRepository {

    Set<String> favourites(UUID playerId, String game);

    boolean toggle(UUID playerId, String game, String arena, Instant at);
}

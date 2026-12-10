package br.com.muxe.core.common.play.infrastructure.postgres;

import br.com.muxe.core.common.persistence.sql.Column;
import br.com.muxe.core.common.persistence.sql.Select;
import br.com.muxe.core.common.persistence.sql.Sql;
import br.com.muxe.core.common.persistence.sql.Table;
import br.com.muxe.core.common.persistence.sql.Write;
import br.com.muxe.core.common.persistence.sql.type.SqlType;
import br.com.muxe.core.common.play.domain.FavouriteMapRepository;
import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

public final class PostgresFavouriteMapRepository implements FavouriteMapRepository {

    private static final Table FAVOURITES = Table.of("core", "favourite_maps");
    private static final Column<UUID> PLAYER_ID = FAVOURITES.column("player_id", SqlType.UUID);
    private static final Column<String> GAME = FAVOURITES.column("game", SqlType.TEXT);
    private static final Column<String> ARENA = FAVOURITES.column("arena", SqlType.TEXT);
    private static final Column<Instant> CREATED_AT = FAVOURITES.column("created_at", SqlType.TIMESTAMPTZ);

    private static final Select<String> FIND = Sql.select(ARENA).from(FAVOURITES)
        .where(PLAYER_ID.eq().and(GAME.eq()))
        .orderBy(ARENA.asc())
        .map(row -> row.get(ARENA))
        .named("play.favourites.find");

    private static final Write<Void> REMOVE = Sql.deleteFrom(FAVOURITES)
        .where(PLAYER_ID.eq().and(GAME.eq()).and(ARENA.eq()))
        .named("play.favourites.remove");

    private static final Write<Void> ADD = Sql.<Void>insertInto(FAVOURITES)
        .value(PLAYER_ID)
        .value(GAME)
        .value(ARENA)
        .value(CREATED_AT)
        .onConflict(PLAYER_ID, GAME, ARENA).doNothing()
        .named("play.favourites.add");

    @Override
    public Set<String> favourites(UUID playerId, String game) {
        return Collections.unmodifiableSet(new LinkedHashSet<>(FIND.list(PLAYER_ID.is(playerId), GAME.is(game))));
    }

    @Override
    public boolean toggle(UUID playerId, String game, String arena, Instant at) {
        if (REMOVE.execute(PLAYER_ID.is(playerId), GAME.is(game), ARENA.is(arena)) > 0) {
            return false;
        }
        ADD.execute(PLAYER_ID.is(playerId), GAME.is(game), ARENA.is(arena), CREATED_AT.is(at));
        return true;
    }
}

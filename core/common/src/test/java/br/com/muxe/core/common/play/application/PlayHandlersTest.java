package br.com.muxe.core.common.play.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.muxe.core.common.play.PlayModule;
import br.com.muxe.core.common.play.application.command.ToggleFavouriteMapCommand;
import br.com.muxe.core.common.play.application.command.ToggleFavouriteMapHandler;
import br.com.muxe.core.common.play.application.query.FindFavouriteMapsHandler;
import br.com.muxe.core.common.play.application.query.FindFavouriteMapsQuery;
import br.com.muxe.core.common.play.application.query.FindPlayTopHandler;
import br.com.muxe.core.common.play.application.query.FindPlayTopQuery;
import br.com.muxe.core.common.play.domain.FavouriteMapRepository;
import br.com.muxe.core.common.play.domain.PlayTopEntry;
import br.com.muxe.core.common.play.domain.PlayTopRepository;
import br.com.muxe.core.common.result.Result;
import br.com.muxe.core.common.testing.DirectTransactions;
import br.com.muxe.core.common.testing.MutableClock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PlayHandlersTest {

    private final Map<String, Set<String>> stored = new HashMap<>();
    private final FavouriteMapRepository repository = new FavouriteMapRepository() {
        @Override
        public Set<String> favourites(UUID playerId, String game) {
            return Collections.unmodifiableSet(new TreeSet<>(stored.getOrDefault(playerId + game, Set.of())));
        }

        @Override
        public boolean toggle(UUID playerId, String game, String arena, Instant at) {
            Set<String> arenas = stored.computeIfAbsent(playerId + game, ignored -> new TreeSet<>());
            return arenas.remove(arena) ? false : arenas.add(arena);
        }
    };
    private final List<LocalDate> askedDays = new ArrayList<>();
    private final PlayTopRepository tops = (game, key, day, limit) -> {
        askedDays.add(day);
        return List.of(new PlayTopEntry(UUID.randomUUID(), game + ":" + key, limit));
    };
    private final MutableClock clock = new MutableClock(Instant.parse("2026-12-10T02:30:00Z"));
    private final ToggleFavouriteMapHandler toggle = new ToggleFavouriteMapHandler(repository, new DirectTransactions(), clock);
    private final FindFavouriteMapsHandler find = new FindFavouriteMapsHandler(repository, new DirectTransactions());
    private final FindPlayTopHandler top = new FindPlayTopHandler(tops, new DirectTransactions(), clock, PlayModule.ZONE);
    private final UUID player = UUID.randomUUID();

    @Test
    void eachGameKeepsItsOwnFavouriteMaps() {
        assertThat(toggle.handle(new ToggleFavouriteMapCommand(player, "bedwars", "farol"))).isEqualTo(Result.success(true));
        assertThat(toggle.handle(new ToggleFavouriteMapCommand(player, "duels", "casa_na_arvore"))).isEqualTo(Result.success(true));

        assertThat(find.handle(new FindFavouriteMapsQuery(player, "bedwars"))).containsExactly("farol");
        assertThat(find.handle(new FindFavouriteMapsQuery(player, "duels"))).containsExactly("casa_na_arvore");

        assertThat(toggle.handle(new ToggleFavouriteMapCommand(player, "bedwars", "farol"))).isEqualTo(Result.success(false));
        assertThat(find.handle(new FindFavouriteMapsQuery(player, "bedwars"))).isEmpty();
    }

    @Test
    void aFavouriteNeedsAGameAndAnArena() {
        assertThatThrownBy(() -> new ToggleFavouriteMapCommand(player, " ", "farol")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ToggleFavouriteMapCommand(player, "bedwars", "")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void theTopOfTheDayFollowsTheNetworkTimeZone() {
        List<PlayTopEntry> found = top.handle(new FindPlayTopQuery("duels", "modo:sumo", 3));

        assertThat(found).extracting(PlayTopEntry::name).containsExactly("duels:modo:sumo");
        assertThat(askedDays).containsExactly(LocalDate.of(2026, 12, 9));
        assertThatThrownBy(() -> new FindPlayTopQuery("duels", "sumo", 0)).isInstanceOf(IllegalArgumentException.class);
    }
}

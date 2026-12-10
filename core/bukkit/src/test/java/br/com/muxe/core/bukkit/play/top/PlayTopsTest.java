package br.com.muxe.core.bukkit.play.top;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.common.cqrs.bus.SimpleQueryBus;
import br.com.muxe.core.common.play.application.query.FindPlayTopQuery;
import br.com.muxe.core.common.play.domain.PlayTopEntry;
import br.com.muxe.core.common.testing.MutableClock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;

class PlayTopsTest {

    private final List<FindPlayTopQuery> asked = new ArrayList<>();
    private final MutableClock clock = new MutableClock(Instant.parse("2026-12-10T12:00:00Z"));
    private final SimpleQueryBus queries = new SimpleQueryBus(Runnable::run, List.of());
    private final PlayTops tops = new PlayTops(queries, clock, Duration.ofSeconds(60), Logger.getAnonymousLogger());

    PlayTopsTest() {
        queries.register(FindPlayTopQuery.class, query -> {
            asked.add(query);
            return List.of(new PlayTopEntry(UUID.randomUUID(), query.key(), asked.size()));
        });
    }

    @Test
    void aTopIsLoadedOnceUntilItGetsOld() {
        assertThat(tops.of("duels", "sumo")).isEmpty();

        tops.load("duels", Set.of("sumo"), 3).join();
        tops.load("duels", Set.of("sumo"), 3).join();

        assertThat(asked).hasSize(1);
        assertThat(asked.getFirst()).isEqualTo(new FindPlayTopQuery("duels", "sumo", 3));
        assertThat(tops.of("duels", "sumo")).extracting(PlayTopEntry::value).containsExactly(1L);

        clock.advance(Duration.ofSeconds(61));
        tops.load("duels", Set.of("sumo"), 3).join();

        assertThat(asked).hasSize(2);
        assertThat(tops.of("duels", "sumo")).extracting(PlayTopEntry::value).containsExactly(2L);
    }

    @Test
    void eachGameKeepsItsOwnTopsAndNothingIsAskedWithoutPlaces() {
        tops.load("bedwars", Set.of("solo"), 3).join();
        tops.load("duels", Set.of("solo"), 0).join();

        assertThat(asked).extracting(FindPlayTopQuery::game).containsExactly("bedwars");
        assertThat(tops.of("duels", "solo")).isEmpty();
    }
}

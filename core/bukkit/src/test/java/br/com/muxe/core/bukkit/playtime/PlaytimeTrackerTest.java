package br.com.muxe.core.bukkit.playtime;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.common.cqrs.bus.SimpleCommandBus;
import br.com.muxe.core.common.cqrs.bus.SimpleQueryBus;
import br.com.muxe.core.common.playtime.PlaytimeModule;
import br.com.muxe.core.common.playtime.domain.PlaytimeRepository;
import br.com.muxe.core.common.testing.DirectTransactions;
import br.com.muxe.core.common.testing.MutableClock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;

class PlaytimeTrackerTest {

    private final Map<UUID, Duration> stored = new HashMap<>();
    private final MutableClock clock = new MutableClock(Instant.parse("2026-12-02T12:00:00Z"));
    private final PlaytimeTracker tracker;
    private final UUID player = UUID.randomUUID();

    PlaytimeTrackerTest() {
        SimpleCommandBus commands = new SimpleCommandBus(Runnable::run, List.of());
        SimpleQueryBus queries = new SimpleQueryBus(Runnable::run, List.of());
        PlaytimeModule.register(commands, queries, new PlaytimeRepository() {
            @Override
            public Duration find(UUID playerId) {
                return stored.getOrDefault(playerId, Duration.ZERO);
            }

            @Override
            public void add(UUID playerId, Duration played, Instant at) {
                stored.merge(playerId, played, Duration::plus);
            }
        }, new DirectTransactions(), clock);
        tracker = new PlaytimeTracker(commands, queries, clock, Logger.getLogger("test"));
    }

    @Test
    void theTimePlayedIsTheSavedTotalPlusTheCurrentSession() {
        stored.put(player, Duration.ofHours(870));

        tracker.joined(player);
        clock.advance(Duration.ofMinutes(20));

        assertThat(tracker.played(player)).isEqualTo(Duration.ofHours(870).plusMinutes(20));
    }

    @Test
    void theSessionIsSavedEveryFewMinutesAndOnQuitWithoutCountingTwice() {
        tracker.joined(player);
        clock.advance(Duration.ofMinutes(5));
        tracker.run();
        clock.advance(Duration.ofMinutes(3).plusMillis(500));
        tracker.left(player);

        assertThat(stored.get(player)).isEqualTo(Duration.ofMinutes(8));
        assertThat(tracker.played(player)).isZero();
    }
}

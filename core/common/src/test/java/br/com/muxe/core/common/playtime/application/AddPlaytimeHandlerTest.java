package br.com.muxe.core.common.playtime.application;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.common.playtime.application.command.AddPlaytimeCommand;
import br.com.muxe.core.common.playtime.application.command.AddPlaytimeHandler;
import br.com.muxe.core.common.playtime.application.query.FindPlaytimeHandler;
import br.com.muxe.core.common.playtime.application.query.FindPlaytimeQuery;
import br.com.muxe.core.common.playtime.domain.PlaytimeRepository;
import br.com.muxe.core.common.testing.DirectTransactions;
import br.com.muxe.core.common.testing.MutableClock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AddPlaytimeHandlerTest {

    private final Map<UUID, Duration> stored = new HashMap<>();
    private final PlaytimeRepository repository = new PlaytimeRepository() {
        @Override
        public Duration find(UUID playerId) {
            return stored.getOrDefault(playerId, Duration.ZERO);
        }

        @Override
        public void add(UUID playerId, Duration played, Instant at) {
            stored.merge(playerId, played, Duration::plus);
        }
    };
    private final AddPlaytimeHandler add = new AddPlaytimeHandler(repository, new DirectTransactions(), new MutableClock(Instant.parse("2026-12-02T12:00:00Z")));
    private final FindPlaytimeHandler find = new FindPlaytimeHandler(repository, new DirectTransactions());
    private final UUID player = UUID.randomUUID();

    @Test
    void sessionsAddUpInWholeSecondsAndEmptyOnesAreIgnored() {
        add.handle(new AddPlaytimeCommand(player, Duration.ofMinutes(30).plusMillis(900)));
        add.handle(new AddPlaytimeCommand(player, Duration.ofHours(2)));
        add.handle(new AddPlaytimeCommand(player, Duration.ofMillis(400)));
        add.handle(new AddPlaytimeCommand(player, Duration.ofSeconds(-5)));

        assertThat(find.handle(new FindPlaytimeQuery(player))).isEqualTo(Duration.ofMinutes(150));
        assertThat(find.handle(new FindPlaytimeQuery(UUID.randomUUID()))).isZero();
    }
}

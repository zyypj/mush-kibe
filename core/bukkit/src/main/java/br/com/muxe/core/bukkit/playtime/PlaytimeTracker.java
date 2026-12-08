package br.com.muxe.core.bukkit.playtime;

import br.com.muxe.core.common.cqrs.command.CommandBus;
import br.com.muxe.core.common.cqrs.query.QueryBus;
import br.com.muxe.core.common.playtime.application.command.AddPlaytimeCommand;
import br.com.muxe.core.common.playtime.application.query.FindPlaytimeQuery;
import br.com.muxe.core.common.result.Result;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlaytimeTracker implements Listener, Runnable {

    public static final long FLUSH_TICKS = 20L * 60 * 5;

    private final CommandBus commands;
    private final QueryBus queries;
    private final Clock clock;
    private final Logger logger;
    private final Map<UUID, Duration> stored = new ConcurrentHashMap<>();
    private final Map<UUID, Instant> since = new ConcurrentHashMap<>();

    public PlaytimeTracker(CommandBus commands, QueryBus queries, Clock clock, Logger logger) {
        this.commands = commands;
        this.queries = queries;
        this.clock = clock;
        this.logger = logger;
    }

    public Duration played(UUID player) {
        Instant start = since.get(player);
        Duration session = start == null ? Duration.ZERO : Duration.between(start, clock.instant());
        return stored.getOrDefault(player, Duration.ZERO).plus(session.isNegative() ? Duration.ZERO : session);
    }

    public void joined(UUID player) {
        since.put(player, clock.instant());
        queries.ask(new FindPlaytimeQuery(player)).whenComplete((total, error) -> {
            if (error != null) {
                logger.log(Level.WARNING, "Could not load the play time of " + player + ": " + error.getMessage());
            } else if (since.containsKey(player)) {
                stored.merge(player, total, Duration::plus);
            }
        });
    }

    public void left(UUID player) {
        save(player);
        since.remove(player);
        stored.remove(player);
    }

    @Override
    public void run() {
        List.copyOf(since.keySet()).forEach(this::save);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        joined(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        left(event.getPlayer().getUniqueId());
    }

    private void save(UUID player) {
        Instant start = since.get(player);
        if (start == null) {
            return;
        }
        Instant now = clock.instant();
        Duration session = Duration.ofSeconds(Duration.between(start, now).toSeconds());
        if (session.isNegative() || session.isZero()) {
            return;
        }
        since.put(player, start.plus(session));
        stored.merge(player, session, Duration::plus);
        commands.dispatch(new AddPlaytimeCommand(player, session)).whenComplete((result, error) -> {
            if (error != null) {
                logger.log(Level.WARNING, "Could not save the play time of " + player + ": " + error.getMessage());
            } else if (result instanceof Result.Failure<Void> failure) {
                logger.warning("Could not save the play time of " + player + ": " + failure.problem().message());
            }
        });
    }
}

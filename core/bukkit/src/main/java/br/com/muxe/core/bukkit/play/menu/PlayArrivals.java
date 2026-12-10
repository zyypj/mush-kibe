package br.com.muxe.core.bukkit.play.menu;

import br.com.muxe.core.common.store.ExpiringStore;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;

public final class PlayArrivals implements Listener {

    public static final String KEY_PREFIX = "play.arrival:";
    public static final Duration TTL = Duration.ofSeconds(60);
    public static final long DELAY_TICKS = 20L;

    private final Plugin plugin;
    private final ExpiringStore store;
    private final Executor async;
    private final Executor mainThread;
    private final Logger logger;
    private volatile Predicate<Arrival> handles = arrival -> false;
    private volatile BiConsumer<Player, Arrival> run = (player, arrival) -> {
    };

    public PlayArrivals(Plugin plugin, ExpiringStore store, Executor async, Executor mainThread, Logger logger) {
        this.plugin = plugin;
        this.store = store;
        this.async = async;
        this.mainThread = mainThread;
        this.logger = logger;
    }

    void handleWith(Predicate<Arrival> handles, BiConsumer<Player, Arrival> run) {
        this.handles = handles;
        this.run = run;
    }

    public CompletableFuture<Void> remember(UUID playerId, Arrival arrival) {
        return CompletableFuture.runAsync(() -> store.put(key(playerId), arrival.encode(), TTL), async);
    }

    public static String key(UUID playerId) {
        return KEY_PREFIX + playerId;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();
        CompletableFuture.supplyAsync(() -> store.get(key(playerId)).flatMap(Arrival::decode).filter(handles).map(arrival -> {
            store.delete(key(playerId));
            return arrival;
        }), async).whenCompleteAsync((found, error) -> {
            if (error != null) {
                logger.log(Level.WARNING, "Could not read the arrival of " + playerId, error);
                return;
            }
            found.ifPresent(arrival -> plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (player.isOnline()) {
                    run.accept(player, arrival);
                }
            }, DELAY_TICKS));
        }, mainThread);
    }
}

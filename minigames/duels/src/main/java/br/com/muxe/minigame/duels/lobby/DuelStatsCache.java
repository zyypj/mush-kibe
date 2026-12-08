package br.com.muxe.minigame.duels.lobby;

import br.com.muxe.core.bukkit.api.MuxeCore;
import br.com.muxe.minigame.duels.stats.application.query.FindDuelStatsQuery;
import br.com.muxe.minigame.duels.stats.domain.DuelStats;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;

public final class DuelStatsCache implements Listener {

    public static final long REFRESH_TICKS = 20L * 30;

    private final Plugin plugin;
    private final MuxeCore core;
    private final Map<UUID, DuelStats> stats = new ConcurrentHashMap<>();

    public DuelStatsCache(Plugin plugin, MuxeCore core) {
        this.plugin = plugin;
        this.core = core;
    }

    public void start() {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        plugin.getServer().getOnlinePlayers().forEach(player -> load(player.getUniqueId()));
        plugin.getServer().getScheduler().runTaskTimer(plugin, () -> plugin.getServer().getOnlinePlayers().forEach(player -> load(player.getUniqueId())),
            REFRESH_TICKS, REFRESH_TICKS);
    }

    public DuelStats of(UUID playerId) {
        return stats.getOrDefault(playerId, DuelStats.EMPTY);
    }

    public CompletableFuture<DuelStats> load(UUID playerId) {
        return core.queries().ask(new FindDuelStatsQuery(playerId)).whenComplete((loaded, error) -> {
            if (error != null) {
                plugin.getLogger().log(Level.WARNING, "Could not load the Duels stats of " + playerId, error);
            } else if (plugin.getServer().getPlayer(playerId) != null) {
                stats.put(playerId, loaded);
            }
        });
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        load(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        stats.remove(event.getPlayer().getUniqueId());
    }
}

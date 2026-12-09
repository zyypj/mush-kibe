package br.com.muxe.minigame.duels.profile;

import br.com.muxe.core.bukkit.api.MuxeCore;
import br.com.muxe.minigame.duels.kit.KitLayout;
import br.com.muxe.minigame.duels.preferences.application.command.SaveKitLayoutCommand;
import br.com.muxe.minigame.duels.preferences.application.command.SavePreferencesCommand;
import br.com.muxe.minigame.duels.preferences.application.query.FindPreferencesQuery;
import br.com.muxe.minigame.duels.preferences.application.query.FindPreferencesQuery.Found;
import br.com.muxe.minigame.duels.preferences.domain.DuelPreferences;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlayerProfiles implements Listener {

    private final MuxeCore core;
    private final Logger logger;
    private final Map<UUID, Found> profiles = new ConcurrentHashMap<>();

    public PlayerProfiles(MuxeCore core, Logger logger) {
        this.core = core;
        this.logger = logger;
    }

    public void load(UUID player) {
        core.queries().ask(new FindPreferencesQuery(player)).whenComplete((found, error) -> {
            if (error != null) {
                logger.log(Level.WARNING, "Could not load the Duels preferences of " + player, error);
                return;
            }
            profiles.put(player, found);
        });
    }

    public Found of(UUID player) {
        return profiles.getOrDefault(player, Found.EMPTY);
    }

    public Optional<DuelPreferences> loaded(UUID player) {
        return Optional.ofNullable(profiles.get(player)).map(Found::preferences);
    }

    public DuelPreferences preferences(UUID player) {
        return of(player).preferences();
    }

    public KitLayout layout(UUID player, String kit) {
        return of(player).layouts().getOrDefault(kit, KitLayout.DEFAULT);
    }

    public void updatePreferences(UUID player, UnaryOperator<DuelPreferences> change) {
        Found current = of(player);
        DuelPreferences changed = change.apply(current.preferences());
        profiles.put(player, new Found(changed, current.layouts()));
        core.commands().dispatch(new SavePreferencesCommand(player, changed)).whenComplete((result, error) -> {
            if (error != null) {
                logger.log(Level.WARNING, "Could not save the Duels preferences of " + player, error);
            }
        });
    }

    public void saveLayout(UUID player, String kit, KitLayout layout) {
        Found current = of(player);
        Map<String, KitLayout> layouts = new HashMap<>(current.layouts());
        if (layout.isDefault()) {
            layouts.remove(kit);
        } else {
            layouts.put(kit, layout);
        }
        profiles.put(player, new Found(current.preferences(), layouts));
        core.commands().dispatch(new SaveKitLayoutCommand(player, kit, layout)).whenComplete((result, error) -> {
            if (error != null) {
                logger.log(Level.WARNING, "Could not save the " + kit + " layout of " + player, error);
            }
        });
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent event) {
        load(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        profiles.remove(event.getPlayer().getUniqueId());
    }
}

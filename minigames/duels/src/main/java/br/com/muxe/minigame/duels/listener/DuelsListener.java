package br.com.muxe.minigame.duels.listener;

import br.com.muxe.minigame.api.match.MatchPhase;
import br.com.muxe.minigame.api.runtime.MatchRuntime;
import br.com.muxe.minigame.api.runtime.MatchService;
import br.com.muxe.minigame.duels.arena.DuelsArena;
import br.com.muxe.minigame.duels.match.DuelMatch;
import br.com.muxe.minigame.duels.mode.FamilyRules;
import java.util.Optional;
import org.bukkit.Material;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public final class DuelsListener implements Listener {

    private static final long TICKS_PER_SECOND = 20L;

    private final Plugin plugin;
    private final MatchService<DuelsArena, DuelMatch> rooms;

    public DuelsListener(Plugin plugin, MatchService<DuelsArena, DuelMatch> rooms) {
        this.plugin = plugin;
        this.rooms = rooms;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (event.getFrom().getBlockX() == event.getTo().getBlockX() && event.getFrom().getBlockY() == event.getTo().getBlockY()
            && event.getFrom().getBlockZ() == event.getTo().getBlockZ()) {
            return;
        }
        rooms.of(event.getPlayer().getUniqueId()).ifPresent(runtime -> runtime.state().moved(event.getPlayer(), event.getTo()));
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || event instanceof EntityDamageByEntityEvent || event.getCause() == DamageCause.VOID) {
            return;
        }
        playing(player).filter(runtime -> !runtime.state().rules().damage()).ifPresent(runtime -> event.setDamage(0));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onRegain(EntityRegainHealthEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (event.getRegainReason() != RegainReason.SATIATED && event.getRegainReason() != RegainReason.REGEN) {
            return;
        }
        playing(player).filter(runtime -> !runtime.state().rules().naturalRegen()).ifPresent(runtime -> event.setCancelled(true));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShoot(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof Arrow arrow) || !(arrow.getShooter() instanceof Player player)) {
            return;
        }
        playing(player).ifPresent(runtime -> {
            runtime.state().shot(player.getUniqueId());
            FamilyRules rules = runtime.state().rules();
            if (rules.arrowRegenSeconds() <= 0) {
                return;
            }
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (runtime.match().phase() == MatchPhase.PLAYING && runtime.match().isAlive(player.getUniqueId()) && player.isOnline()
                    && !player.getInventory().contains(Material.ARROW)) {
                    player.getInventory().addItem(new ItemStack(Material.ARROW));
                }
            }, rules.arrowRegenSeconds() * TICKS_PER_SECOND);
        });
    }

    private Optional<MatchRuntime<DuelMatch>> playing(Player player) {
        return rooms.of(player.getUniqueId())
            .filter(runtime -> runtime.match().phase() == MatchPhase.PLAYING && runtime.match().isAlive(player.getUniqueId()));
    }
}

package br.com.muxe.minigame.duels.listener;

import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.minigame.api.match.MatchPhase;
import br.com.muxe.minigame.api.runtime.MatchRuntime;
import br.com.muxe.minigame.api.runtime.MatchService;
import br.com.muxe.minigame.duels.arena.DuelsArena;
import br.com.muxe.minigame.duels.match.DuelMatch;
import java.util.Optional;
import org.bukkit.Material;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerEggThrowEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public final class DuelsListener implements Listener {

    private final MatchService<DuelsArena, DuelMatch> rooms;
    private final MessageCatalog messages;

    public DuelsListener(MatchService<DuelsArena, DuelMatch> rooms, MessageCatalog messages) {
        this.rooms = rooms;
        this.messages = messages;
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
        playing(player).ifPresent(runtime -> {
            if (event.getCause() == DamageCause.FALL && !runtime.state().rules().fallDamage()) {
                event.setCancelled(true);
            } else if (!runtime.state().rules().damage()) {
                event.setDamage(0);
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent event) {
        if (event.getItem().getType() != Material.GOLDEN_APPLE) {
            return;
        }
        playing(event.getPlayer()).filter(runtime -> runtime.state().rules().instantGoldenApple())
            .ifPresent(runtime -> runtime.state().ateGoldenApple(event.getPlayer()));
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
            runtime.state().regainArrow(player);
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPunch(BlockDamageEvent event) {
        playing(event.getPlayer()).flatMap(runtime -> runtime.state().blockArena()).ifPresent(arena -> arena.punched(event.getPlayer(), event.getBlock()));
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEggThrow(PlayerEggThrowEvent event) {
        playing(event.getPlayer()).ifPresent(runtime -> event.setHatching(false));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        playing(event.getPlayer()).flatMap(runtime -> runtime.state().blockArena()).ifPresent(arena -> {
            event.setCancelled(true);
            event.getPlayer().sendMessage(messages.get(event.getPlayer(), "cannot-drop"));
        });
    }

    private Optional<MatchRuntime<DuelMatch>> playing(Player player) {
        return rooms.of(player.getUniqueId())
            .filter(runtime -> runtime.match().phase() == MatchPhase.PLAYING && runtime.match().isAlive(player.getUniqueId()));
    }
}

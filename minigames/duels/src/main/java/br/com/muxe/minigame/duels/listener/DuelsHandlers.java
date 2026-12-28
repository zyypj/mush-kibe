package br.com.muxe.minigame.duels.listener;

import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.minigame.api.listener.GameHandlers;
import br.com.muxe.minigame.api.match.Participant;
import br.com.muxe.minigame.api.runtime.MatchRuntime;
import br.com.muxe.minigame.api.runtime.MatchService;
import br.com.muxe.minigame.api.runtime.Playing;
import br.com.muxe.minigame.duels.arena.DuelsArena;
import br.com.muxe.minigame.duels.game.Soups;
import br.com.muxe.minigame.duels.game.HealthPoints;
import br.com.muxe.minigame.duels.match.DuelMatch;
import br.com.muxe.minigame.duels.match.blocksumo.BlockArena;
import br.com.muxe.minigame.duels.mode.FamilyRules;
import br.com.muxe.minigame.engine.team.TeamColor;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class DuelsHandlers implements GameHandlers<DuelMatch> {

    private static final double LETHAL_DAMAGE = 1000;
    public static final int HEAD_REGENERATION_TICKS = 100;
    public static final int HEAD_ABSORPTION_TICKS = 2400;
    public static final int SKULL_PLAYER = 3;

    private final Plugin plugin;
    private final MatchService<DuelsArena, DuelMatch> rooms;
    private final MessageCatalog messages;
    private final BiConsumer<Player, String> playAgain;
    private final Explosives explosives = new Explosives();

    public DuelsHandlers(Plugin plugin, MatchService<DuelsArena, DuelMatch> rooms, MessageCatalog messages, BiConsumer<Player, String> playAgain) {
        this.plugin = plugin;
        this.rooms = rooms;
        this.messages = messages;
        this.playAgain = playAgain;
    }

    @Override
    public Optional<UUID> attacker(Entity damager) {
        return explosives.owner(damager).map(plugin.getServer()::getPlayer).map(Player::getUniqueId);
    }

    @Override
    public boolean selfDamage(Playing<DuelMatch> victim, Entity damager, EntityDamageEvent event) {
        return damager instanceof EnderPearl && !victim.state().rules().damage();
    }

    @Override
    public void damaged(Playing<DuelMatch> victim, Optional<Participant> attacker, EntityDamageByEntityEvent event) {
        DuelMatch state = victim.state();
        if (!state.rules().damage()) {
            event.setDamage(0);
        } else {
            double health = event.getEntity() instanceof Player hurt ? hurt.getHealth() : event.getFinalDamage();
            attacker.ifPresent(participant -> state.dealt(participant, Math.min(event.getFinalDamage(), health)));
        }
        attacker.ifPresent(state::hit);
        if (attacker.isPresent() && event.getEntity() instanceof Player hurt && HealthPoints.lands(hurt.getNoDamageTicks(), hurt.getMaximumNoDamageTicks())
            && state.lastPointTaken(victim.participant())) {
            event.setDamage(LETHAL_DAMAGE);
        }
    }

    @Override
    public void interact(Playing<DuelMatch> playing, PlayerInteractEvent event) {
        boolean rightClick = event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK;
        ItemStack item = event.getItem();
        if (!rightClick || item == null) {
            return;
        }
        Player player = event.getPlayer();
        FamilyRules rules = playing.state().rules();
        if (item.getType() == Material.MUSHROOM_SOUP && rules.soups()) {
            event.setCancelled(true);
            drinkSoup(player);
        } else if (item.getType() == Material.SKULL_ITEM && item.getDurability() == SKULL_PLAYER && rules.goldenHeads()) {
            event.setCancelled(true);
            eatHead(player);
        } else if (item.getType() == Material.FIREBALL && rules.fireballs()) {
            event.setCancelled(true);
            consumeOne(player);
            explosives.launch(player);
        }
    }

    @Override
    public void place(Playing<DuelMatch> playing, BlockPlaceEvent event) {
        DuelMatch state = playing.state();
        if (!state.rules().build()) {
            event.setCancelled(true);
            return;
        }
        Optional<BlockArena> arena = state.blockArena();
        if (arena.filter(blocks -> blocks.opensZone(event.getPlayer(), event.getItemInHand()) || blocks.refuses(event.getBlockPlaced())).isPresent()) {
            event.setCancelled(true);
            return;
        }
        if (!state.mayBuild(event.getBlockPlaced())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(messages.get(event.getPlayer(), state.isProtected(event.getBlockPlaced()) ? "cannot-place" : "build-limit"));
            return;
        }
        if (event.getBlockPlaced().getType() == Material.TNT && state.rules().tnt()) {
            event.getBlockPlaced().setType(Material.AIR, false);
            explosives.prime(event.getPlayer(), event.getBlockPlaced());
            return;
        }
        state.placed(event.getPlayer().getUniqueId(), event.getBlockPlaced(), event.getItemInHand());
        arena.ifPresent(blocks -> blocks.placed(event.getPlayer(), event.getBlockPlaced()));
    }

    @Override
    public void breakBlock(Playing<DuelMatch> playing, BlockBreakEvent event) {
        DuelMatch state = playing.state();
        Block block = event.getBlock();
        Optional<TeamColor> bed = state.bedOwner(block);
        if (bed.isPresent()) {
            event.setCancelled(true);
            state.breakBed(event.getPlayer(), block, bed.get());
            return;
        }
        if (state.isCage(block) || !state.rules().build()) {
            event.setCancelled(true);
            return;
        }
        if (!state.rules().breakMap() && !state.runtime().match().wasPlaced(block.getX(), block.getY(), block.getZ())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(messages.get(event.getPlayer(), "cannot-break"));
            return;
        }
        if (state.crush(event.getPlayer(), block) || state.blockArena().filter(blocks -> blocks.crush(event.getPlayer(), block)).isPresent()) {
            event.setCancelled(true);
        }
    }

    @Override
    public void emptyBucket(Playing<DuelMatch> playing, PlayerBucketEmptyEvent event, Block target) {
        DuelMatch state = playing.state();
        if (!state.rules().build() || !state.mayBuild(target)) {
            event.setCancelled(true);
        }
    }

    @Override
    public boolean explodes(Entity source, Block block) {
        return rooms.at(block.getLocation()).map(runtime -> {
            DuelMatch state = runtime.state();
            if (state.bedOwner(block).isPresent() || state.isCage(block)) {
                return false;
            }
            return state.rules().breakMap() || runtime.match().wasPlaced(block.getX(), block.getY(), block.getZ());
        }).orElse(false);
    }

    @Override
    public void exploded(Optional<MatchRuntime<DuelMatch>> runtime, EntityExplodeEvent event) {
        runtime.flatMap(found -> found.state().blockArena()).ifPresent(arena -> arena.exploded(List.copyOf(event.blockList())));
    }

    @Override
    public void pickup(Playing<DuelMatch> playing, PlayerPickupItemEvent event) {
        playing.state().blockArena().ifPresent(arena -> arena.pickup(event.getPlayer(), event));
    }

    @Override
    public void playAgain(Player player, String mode) {
        playAgain.accept(player, mode);
    }

    private static void drinkSoup(Player player) {
        if (!Soups.worthDrinking(player.getHealth(), player.getMaxHealth())) {
            return;
        }
        player.setHealth(Soups.healed(player.getHealth(), player.getMaxHealth()));
        player.setItemInHand(new ItemStack(Material.BOWL));
    }

    private static void eatHead(Player player) {
        consumeOne(player);
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, HEAD_REGENERATION_TICKS, 1), true);
        player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, HEAD_ABSORPTION_TICKS, 0), true);
    }

    private static void consumeOne(Player player) {
        ItemStack hand = player.getItemInHand();
        if (hand.getAmount() > 1) {
            hand.setAmount(hand.getAmount() - 1);
        } else {
            player.setItemInHand(null);
        }
    }
}

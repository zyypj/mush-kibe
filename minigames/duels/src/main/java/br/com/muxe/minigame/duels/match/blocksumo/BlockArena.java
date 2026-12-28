package br.com.muxe.minigame.duels.match.blocksumo;

import br.com.muxe.minigame.api.match.MatchPhase;
import br.com.muxe.minigame.api.runtime.MatchRuntime;
import br.com.muxe.minigame.duels.game.blocksumo.BlockZone;
import br.com.muxe.minigame.duels.match.DuelMatch;
import br.com.muxe.minigame.duels.match.DuelServices;
import br.com.muxe.minigame.duels.mode.BlockArenaRules;
import br.com.muxe.minigame.duels.settings.DuelSounds;
import br.com.muxe.minigame.engine.setup.Point;
import java.util.List;
import java.util.Optional;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class BlockArena {

    private static final Material JACKHAMMER = Material.STONE_AXE;
    private static final Material ZONE = Material.BARRIER;
    private static final double JUST_BELOW = 0.1;

    private final Plugin plugin;
    private final MatchRuntime<DuelMatch> runtime;
    private final DuelServices services;
    private final BlockArenaRules rules;
    private final Optional<Point> goldPoint;
    private final RainbowBlocks blocks;
    private final BlockZones zones;
    private final BonusGifts gifts;
    private final JackhammerSwing jackhammer;
    private Optional<GoldColumn> gold = Optional.empty();
    private Optional<SpecialDrop> special = Optional.empty();
    private final int floor;
    private BukkitTask task;

    public BlockArena(MatchRuntime<DuelMatch> runtime, DuelServices services, BlockArenaRules rules, Optional<Point> goldPoint) {
        DuelSounds sounds = services.settings().sounds();
        this.plugin = services.plugin();
        this.runtime = runtime;
        this.services = services;
        this.rules = rules;
        this.goldPoint = goldPoint;
        this.floor = goldPoint.map(Point::blockY).orElse(Integer.MIN_VALUE);
        this.blocks = new RainbowBlocks(plugin, runtime, rules);
        this.zones = new BlockZones(runtime, blocks, rules.zoneTicks());
        this.gifts = new BonusGifts(runtime, rules.bonusSeconds(), services.arenaItems(), sounds);
        this.jackhammer = new JackhammerSwing(plugin, runtime, blocks, sounds);
    }

    public void start() {
        if (task != null) {
            return;
        }
        Optional<Block> block = goldPoint.map(runtime::location).map(location -> location.getBlock());
        gold = block.map(found -> new GoldColumn(runtime, found, rules.goldSeconds(), services.settings().sounds()));
        special = block.map(found -> new SpecialDrop(runtime, found, rules.specialSeconds(), services.arenaItems(), services.settings().sounds()));
        if (block.isEmpty()) {
            plugin.getLogger().warning("The arena of duel " + runtime.match().code() + " has no gold block: no gold win and no special items");
        }
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 1L, 1L);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    public void second(int elapsed) {
        gifts.second(elapsed);
        special.ifPresent(drop -> drop.second(elapsed));
        for (Player player : runtime.onlinePlayers()) {
            if (runtime.match().isAlive(player.getUniqueId())) {
                blocks.recolor(player.getLocation().subtract(0, JUST_BELOW, 0).getBlock());
            }
        }
    }

    public int bonusLeft(int elapsed) {
        return gifts.left(elapsed);
    }

    public boolean refuses(Block block) {
        return gold.filter(column -> column.covers(block)).isPresent();
    }

    public void placed(Player player, Block block) {
        refill(player);
        blocks.placed(block);
        if (zones.caught(block)) {
            blocks.fade(block, BlockZone.AGE_OF_NEW_BLOCKS);
        } else if (block.getY() > floor) {
            blocks.fade(block, 0);
        }
    }

    public boolean opensZone(Player player, ItemStack item) {
        if (item.getType() != ZONE) {
            return false;
        }
        int slot = player.getInventory().getHeldItemSlot();
        zones.open(player.getLocation());
        plugin.getServer().getScheduler().runTask(plugin, () -> takeOne(player, slot));
        return true;
    }

    public boolean crush(Player breaker, Block block) {
        if (!blocks.isPlaced(block)) {
            return false;
        }
        blocks.destroy(block, breaker);
        return true;
    }

    public void punched(Player player, Block block) {
        ItemStack tool = player.getItemInHand();
        if (tool != null && tool.getType() == JACKHAMMER && blocks.isPlaced(block)) {
            jackhammer.swing(player, block);
        }
    }

    public void exploded(List<Block> broken) {
        broken.forEach(blocks::forget);
    }

    public void pickup(Player player, PlayerPickupItemEvent event) {
        special.ifPresent(drop -> drop.pickup(player, event));
    }

    private void tick() {
        if (runtime.match().phase() != MatchPhase.PLAYING) {
            return;
        }
        blocks.tick();
        zones.tick();
        special.ifPresent(SpecialDrop::tick);
        gold.ifPresent(GoldColumn::tick);
    }

    private void refill(Player player) {
        ItemStack hand = player.getItemInHand();
        if (hand == null || hand.getType() != Material.WOOL) {
            return;
        }
        ItemStack full = hand.clone();
        full.setAmount(full.getMaxStackSize());
        int slot = player.getInventory().getHeldItemSlot();
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (player.isOnline() && runtime.match().phase() == MatchPhase.PLAYING && runtime.match().isAlive(player.getUniqueId())) {
                player.getInventory().setItem(slot, full);
            }
        });
    }

    private static void takeOne(Player player, int slot) {
        ItemStack item = player.getInventory().getItem(slot);
        if (item == null || item.getType() != ZONE) {
            return;
        }
        if (item.getAmount() > 1) {
            item.setAmount(item.getAmount() - 1);
            player.getInventory().setItem(slot, item);
        } else {
            player.getInventory().setItem(slot, null);
        }
    }
}

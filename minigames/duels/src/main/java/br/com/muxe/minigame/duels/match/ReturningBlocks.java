package br.com.muxe.minigame.duels.match;

import br.com.muxe.core.bukkit.effect.SoundCue;
import br.com.muxe.core.bukkit.nms.BlockCracks;
import br.com.muxe.minigame.api.runtime.MatchRuntime;
import br.com.muxe.minigame.duels.game.BlockFade;
import br.com.muxe.minigame.duels.game.FadingBlocks;
import br.com.muxe.minigame.duels.settings.DuelSounds;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class ReturningBlocks implements FadingBlocks.Effects<Block, ItemStack> {

    private final Plugin plugin;
    private final MatchRuntime<DuelMatch> runtime;
    private final BlockFade fade;
    private final Optional<SoundCue> sound;
    private final FadingBlocks<Block, ItemStack> blocks;
    private BukkitTask task;

    public ReturningBlocks(Plugin plugin, MatchRuntime<DuelMatch> runtime, BlockFade fade, Optional<SoundCue> sound) {
        this.plugin = plugin;
        this.runtime = runtime;
        this.fade = fade;
        this.sound = sound;
        this.blocks = new FadingBlocks<>(fade, this);
    }

    public void start() {
        if (fade.enabled() && task == null) {
            task = plugin.getServer().getScheduler().runTaskTimer(plugin, blocks::tick, 1L, 1L);
        }
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    public void placed(UUID owner, Block block, ItemStack hand) {
        if (!fade.enabled()) {
            return;
        }
        ItemStack item = hand.clone();
        item.setAmount(1);
        blocks.place(owner, block, item);
    }

    public boolean crush(Player breaker, Block block) {
        if (!blocks.standing(block)) {
            return false;
        }
        Material type = block.getType();
        blocks.crush(block);
        for (Player viewer : runtime.onlinePlayers()) {
            if (!viewer.equals(breaker)) {
                viewer.playEffect(block.getLocation(), Effect.STEP_SOUND, type);
            }
        }
        return true;
    }

    public void forgetOwner(UUID owner) {
        blocks.forgetOwner(owner);
    }

    @Override
    public void crack(Block block, int crackId, int stage) {
        BlockCracks.show(runtime.onlinePlayers(), block, crackId, stage);
    }

    @Override
    public void remove(Block block, int crackId) {
        BlockCracks.clear(runtime.onlinePlayers(), block, crackId);
        block.setType(Material.AIR);
        runtime.match().unplaced(block.getX(), block.getY(), block.getZ());
    }

    @Override
    public void giveBack(UUID owner, ItemStack item) {
        if (!runtime.match().isAlive(owner)) {
            return;
        }
        runtime.player(owner).ifPresent(player -> {
            player.getInventory().addItem(item);
            DuelSounds.play(sound, player);
        });
    }
}

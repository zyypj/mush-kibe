package br.com.muxe.minigame.duels.match.blocksumo;

import br.com.muxe.core.bukkit.nms.BlockCracks;
import br.com.muxe.minigame.api.match.MatchPhase;
import br.com.muxe.minigame.api.runtime.MatchRuntime;
import br.com.muxe.minigame.duels.game.BlockFade;
import br.com.muxe.minigame.duels.game.FadingBlocks;
import br.com.muxe.minigame.duels.match.DuelMatch;
import br.com.muxe.minigame.duels.mode.BlockArenaRules;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

final class RainbowBlocks implements FadingBlocks.Effects<Block, ItemStack> {

    private static final byte[] COLORS = {1, 4, 5, 6, 9, 10, 11, 14};

    private final Plugin plugin;
    private final MatchRuntime<DuelMatch> runtime;
    private final BlockArenaRules rules;
    private final FadingBlocks<Block, ItemStack> fading;

    RainbowBlocks(Plugin plugin, MatchRuntime<DuelMatch> runtime, BlockArenaRules rules) {
        this.plugin = plugin;
        this.runtime = runtime;
        this.rules = rules;
        this.fading = new FadingBlocks<>(new BlockFade(rules.fadeTicks()), this);
    }

    void tick() {
        fading.tick();
    }

    void placed(Block block) {
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (runtime.match().phase() == MatchPhase.PLAYING && isPlaced(block)) {
                recolor(block);
            }
        }, rules.recolorTicks());
    }

    void fade(Block block, int age) {
        if (fading.standing(block)) {
            fading.hasten(block, age);
        } else {
            fading.place(null, block, null, age);
        }
    }

    boolean isPlaced(Block block) {
        return block.getType() != Material.AIR && runtime.match().wasPlaced(block.getX(), block.getY(), block.getZ());
    }

    @SuppressWarnings("deprecation")
    void recolor(Block block) {
        if (block.getType() == Material.WOOL) {
            block.setData(COLORS[ThreadLocalRandom.current().nextInt(COLORS.length)]);
        }
    }

    @SuppressWarnings("deprecation")
    void destroy(Block block, Player breaker) {
        Material type = block.getType();
        byte data = block.getData();
        forget(block);
        for (Player viewer : runtime.onlinePlayers()) {
            if (!viewer.equals(breaker)) {
                viewer.playEffect(block.getLocation(), Effect.STEP_SOUND, type.getId() | data << 12);
            }
        }
    }

    void forget(Block block) {
        if (fading.standing(block)) {
            fading.crush(block);
        } else {
            clear(block);
        }
    }

    @Override
    public void crack(Block block, int crackId, int stage) {
        BlockCracks.show(runtime.onlinePlayers(), block, crackId, stage);
    }

    @Override
    public void remove(Block block, int crackId) {
        BlockCracks.clear(runtime.onlinePlayers(), block, crackId);
        clear(block);
    }

    @Override
    public void giveBack(UUID owner, ItemStack item) {
    }

    private void clear(Block block) {
        block.setType(Material.AIR);
        runtime.match().unplaced(block.getX(), block.getY(), block.getZ());
    }
}

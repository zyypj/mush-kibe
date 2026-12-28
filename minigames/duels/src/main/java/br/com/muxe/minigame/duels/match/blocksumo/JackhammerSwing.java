package br.com.muxe.minigame.duels.match.blocksumo;

import br.com.muxe.core.bukkit.nms.BlockCracks;
import br.com.muxe.minigame.api.match.MatchPhase;
import br.com.muxe.minigame.api.runtime.MatchRuntime;
import br.com.muxe.minigame.duels.game.blocksumo.Jackhammer;
import br.com.muxe.minigame.duels.match.DuelMatch;
import br.com.muxe.minigame.duels.settings.DuelSounds;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

final class JackhammerSwing {

    private static final int FIRST_CRACK_ID = -1_000_000;
    private static final int LAST_CRACK = 9;

    private final Plugin plugin;
    private final MatchRuntime<DuelMatch> runtime;
    private final RainbowBlocks blocks;
    private final DuelSounds sounds;
    private int crackId = FIRST_CRACK_ID;

    JackhammerSwing(Plugin plugin, MatchRuntime<DuelMatch> runtime, RainbowBlocks blocks, DuelSounds sounds) {
        this.plugin = plugin;
        this.runtime = runtime;
        this.blocks = blocks;
        this.sounds = sounds;
    }

    void swing(Player player, Block center) {
        wear(player);
        runtime.onlinePlayers().forEach(viewer -> DuelSounds.play(sounds.jackhammer(), viewer));
        for (Jackhammer.Step step : Jackhammer.ripple()) {
            Block block = center.getRelative(step.x(), step.y(), step.z());
            if (blocks.isPlaced(block)) {
                shatter(block, step.delayTicks());
            }
        }
    }

    private void shatter(Block block, int delayTicks) {
        int id = crackId--;
        BlockCracks.show(runtime.onlinePlayers(), block, id, LAST_CRACK);
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            BlockCracks.clear(runtime.onlinePlayers(), block, id);
            if (runtime.match().phase() == MatchPhase.PLAYING && blocks.isPlaced(block)) {
                blocks.destroy(block, null);
            }
        }, delayTicks);
    }

    private static void wear(Player player) {
        ItemStack tool = player.getItemInHand();
        if (Jackhammer.breaks(tool.getDurability(), tool.getType().getMaxDurability())) {
            player.setItemInHand(null);
            player.playSound(player.getLocation(), Sound.ITEM_BREAK, 1f, 1f);
            return;
        }
        tool.setDurability((short) (tool.getDurability() + Jackhammer.WEAR));
        player.setItemInHand(tool);
    }
}

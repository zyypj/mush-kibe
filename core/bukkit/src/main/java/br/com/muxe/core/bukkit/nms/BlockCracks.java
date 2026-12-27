package br.com.muxe.core.bukkit.nms;

import java.util.Collection;
import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.PacketPlayOutBlockBreakAnimation;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

public final class BlockCracks {

    private BlockCracks() {
    }

    public static void show(Collection<? extends Player> viewers, Block block, int crackId, int stage) {
        PacketPlayOutBlockBreakAnimation packet = new PacketPlayOutBlockBreakAnimation(crackId, new BlockPosition(block.getX(), block.getY(), block.getZ()),
            CrackStage.visible(stage));
        for (Player viewer : viewers) {
            if (viewer.getWorld().equals(block.getWorld())) {
                ((CraftPlayer) viewer).getHandle().playerConnection.sendPacket(packet);
            }
        }
    }

    public static void clear(Collection<? extends Player> viewers, Block block, int crackId) {
        show(viewers, block, crackId, CrackStage.NONE);
    }
}

package br.com.muxe.minigame.duels.match;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;

public final class BridgeCages {

    private static final int RADIUS = 1;
    private static final int HEIGHT = 3;

    private final List<Block> placed = new ArrayList<>();
    private final List<Drawn> drawn = new ArrayList<>();

    @SuppressWarnings("deprecation")
    public void remember(List<Block> blocks) {
        for (Block block : blocks) {
            if (block.getType() != Material.AIR) {
                drawn.add(new Drawn(block, block.getTypeId(), block.getData()));
            }
        }
    }

    @SuppressWarnings("deprecation")
    public void restore() {
        for (Drawn cage : drawn) {
            cage.block().setTypeIdAndData(cage.type(), cage.data(), false);
        }
    }

    public void build(Location spawn, int glassData) {
        Block feet = spawn.getBlock();
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                for (int dy = -1; dy <= HEIGHT; dy++) {
                    boolean wall = Math.abs(dx) == RADIUS || Math.abs(dz) == RADIUS;
                    boolean cap = dy == -1 || dy == HEIGHT;
                    if (wall || cap) {
                        set(feet.getRelative(dx, dy, dz), glassData);
                    }
                }
            }
        }
    }

    public boolean isCage(Block block) {
        return placed.contains(block) || drawn.stream().anyMatch(cage -> cage.block().equals(block));
    }

    public void open() {
        for (Drawn cage : drawn) {
            cage.block().setType(Material.AIR, false);
        }
        for (Block block : placed) {
            if (block.getType() == Material.STAINED_GLASS) {
                block.setType(Material.AIR, false);
            }
        }
        placed.clear();
    }

    private record Drawn(Block block, int type, byte data) {
    }

    @SuppressWarnings("deprecation")
    private void set(Block block, int glassData) {
        if (block.getType() != Material.AIR) {
            return;
        }
        block.setTypeIdAndData(Material.STAINED_GLASS.getId(), (byte) glassData, false);
        placed.add(block);
    }
}

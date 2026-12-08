package br.com.muxe.minigame.duels.match;

import br.com.muxe.minigame.duels.settings.SkyWarsLoot;
import br.com.muxe.minigame.engine.world.cell.Cell;
import java.util.List;
import java.util.random.RandomGenerator;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public final class ChestLoot {

    private ChestLoot() {
    }

    public static int fill(World world, Cell cell, SkyWarsLoot loot, RandomGenerator random) {
        int filled = 0;
        for (int chunkX = cell.offsetChunkX(); chunkX < cell.offsetChunkX() + cell.sizeChunks(); chunkX++) {
            for (int chunkZ = cell.offsetChunkZ(); chunkZ < cell.offsetChunkZ() + cell.sizeChunks(); chunkZ++) {
                if (!world.isChunkLoaded(chunkX, chunkZ)) {
                    continue;
                }
                Chunk chunk = world.getChunkAt(chunkX, chunkZ);
                for (BlockState state : chunk.getTileEntities()) {
                    if (state instanceof Chest chest) {
                        fill(chest.getBlockInventory(), loot.draw(random), random);
                        filled++;
                    }
                }
            }
        }
        return filled;
    }

    private static void fill(Inventory inventory, List<ItemStack> items, RandomGenerator random) {
        inventory.clear();
        for (ItemStack item : items) {
            int slot = random.nextInt(inventory.getSize());
            for (int tries = 0; tries < inventory.getSize() && inventory.getItem(slot) != null; tries++) {
                slot = (slot + 1) % inventory.getSize();
            }
            if (inventory.getItem(slot) == null) {
                inventory.setItem(slot, item);
            }
        }
    }
}

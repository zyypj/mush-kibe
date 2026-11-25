package br.com.muxe.minigame.bedwars.game;

import java.util.EnumSet;
import java.util.Set;
import org.bukkit.Material;

public final class BlastProof {

    private static final Set<Material> BLOCKS = EnumSet.of(Material.GLASS, Material.STAINED_GLASS, Material.OBSIDIAN, Material.ENDER_STONE);

    private BlastProof() {
    }

    public static boolean resists(Material material) {
        return BLOCKS.contains(material);
    }
}

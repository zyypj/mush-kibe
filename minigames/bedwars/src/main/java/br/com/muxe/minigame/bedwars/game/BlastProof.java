package br.com.muxe.minigame.bedwars.game;

import java.util.EnumSet;
import java.util.Set;
import org.bukkit.Material;

public final class BlastProof {

    private static final Set<Material> EVERY_BLAST = EnumSet.of(Material.GLASS, Material.STAINED_GLASS, Material.OBSIDIAN);
    private static final Set<Material> FIREBALLS = EnumSet.of(Material.ENDER_STONE);

    private BlastProof() {
    }

    public static boolean resists(Material material, boolean fireball) {
        return EVERY_BLAST.contains(material) || fireball && FIREBALLS.contains(material);
    }
}

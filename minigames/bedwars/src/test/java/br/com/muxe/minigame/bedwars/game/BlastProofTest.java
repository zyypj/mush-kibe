package br.com.muxe.minigame.bedwars.game;

import static org.assertj.core.api.Assertions.assertThat;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

class BlastProofTest {

    @Test
    void glassObsidianAndEndStoneResistExplosionsAndTheOtherBlocksDoNot() {
        assertThat(BlastProof.resists(Material.GLASS)).isTrue();
        assertThat(BlastProof.resists(Material.STAINED_GLASS)).isTrue();
        assertThat(BlastProof.resists(Material.OBSIDIAN)).isTrue();
        assertThat(BlastProof.resists(Material.ENDER_STONE)).isTrue();
        assertThat(BlastProof.resists(Material.WOOL)).isFalse();
        assertThat(BlastProof.resists(Material.WOOD)).isFalse();
        assertThat(BlastProof.resists(Material.HARD_CLAY)).isFalse();
    }
}

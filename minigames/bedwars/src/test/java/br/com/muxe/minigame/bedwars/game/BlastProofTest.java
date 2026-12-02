package br.com.muxe.minigame.bedwars.game;

import static org.assertj.core.api.Assertions.assertThat;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

class BlastProofTest {

    @Test
    void glassAndObsidianResistEveryExplosion() {
        for (boolean fireball : new boolean[]{true, false}) {
            assertThat(BlastProof.resists(Material.GLASS, fireball)).isTrue();
            assertThat(BlastProof.resists(Material.STAINED_GLASS, fireball)).isTrue();
            assertThat(BlastProof.resists(Material.OBSIDIAN, fireball)).isTrue();
        }
    }

    @Test
    void endStoneResistsTheFireballButNotTheTnt() {
        assertThat(BlastProof.resists(Material.ENDER_STONE, true)).isTrue();
        assertThat(BlastProof.resists(Material.ENDER_STONE, false)).isFalse();
    }

    @Test
    void theOtherBlocksBreak() {
        assertThat(BlastProof.resists(Material.WOOL, true)).isFalse();
        assertThat(BlastProof.resists(Material.WOOD, false)).isFalse();
        assertThat(BlastProof.resists(Material.HARD_CLAY, true)).isFalse();
    }
}

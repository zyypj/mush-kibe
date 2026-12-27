package br.com.muxe.core.bukkit.nms;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CrackStageTest {

    @Test
    void aStageStaysInsideTheTenTheClientDrawsAndANegativeOneClearsTheCrack() {
        assertThat(CrackStage.visible(0)).isZero();
        assertThat(CrackStage.visible(9)).isEqualTo(9);
        assertThat(CrackStage.visible(25)).isEqualTo(9);
        assertThat(CrackStage.visible(-4)).isEqualTo(CrackStage.NONE);
    }
}

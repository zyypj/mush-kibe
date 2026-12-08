package br.com.muxe.minigame.duels.level;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LevelCurveTest {

    @Test
    void everyTenLevelsCostFiveHundredMore() {
        assertThat(LevelCurve.cost(0)).isEqualTo(500);
        assertThat(LevelCurve.cost(4)).isEqualTo(500);
        assertThat(LevelCurve.cost(13)).isEqualTo(1000);
        assertThat(LevelCurve.cost(20)).isEqualTo(1500);
    }

    @Test
    void theProgressMatchesTheLevelsMenu() {
        LevelCurve.Progress uhc = LevelCurve.of(2333);

        assertThat(uhc.level()).isEqualTo(4);
        assertThat(uhc.into()).isEqualTo(333);
        assertThat(uhc.needed()).isEqualTo(500);
    }

    @Test
    void noXpIsLevelZero() {
        assertThat(LevelCurve.of(0)).isEqualTo(new LevelCurve.Progress(0, 0, 500));
        assertThat(LevelCurve.of(-10).level()).isZero();
        assertThat(LevelCurve.of(500).level()).isEqualTo(1);
    }
}

package br.com.muxe.core.common.stats.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DuelsLevelsTest {

    @Test
    void everyTenLevelsCostFiveHundredMore() {
        assertThat(DuelsLevels.cost(0)).isEqualTo(500);
        assertThat(DuelsLevels.cost(4)).isEqualTo(500);
        assertThat(DuelsLevels.cost(13)).isEqualTo(1000);
        assertThat(DuelsLevels.cost(20)).isEqualTo(1500);
    }

    @Test
    void theProgressMatchesTheLevelsMenu() {
        DuelsLevels.Progress uhc = DuelsLevels.of(2333);

        assertThat(uhc.level()).isEqualTo(4);
        assertThat(uhc.into()).isEqualTo(333);
        assertThat(uhc.needed()).isEqualTo(500);
    }

    @Test
    void noXpIsLevelZero() {
        assertThat(DuelsLevels.of(0)).isEqualTo(new DuelsLevels.Progress(0, 0, 500));
        assertThat(DuelsLevels.of(-10).level()).isZero();
        assertThat(DuelsLevels.of(500).level()).isEqualTo(1);
    }
}

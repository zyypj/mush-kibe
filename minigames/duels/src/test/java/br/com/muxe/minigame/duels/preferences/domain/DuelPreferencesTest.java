package br.com.muxe.minigame.duels.preferences.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DuelPreferencesTest {

    @Test
    void thePingRangeCyclesFromOffThroughEveryRangeAndBack() {
        DuelPreferences preferences = DuelPreferences.DEFAULTS;

        assertThat(preferences.pingRange()).isZero();
        assertThat(preferences.nextPingRange()).isEqualTo(50);
        assertThat(preferences.withPingRange(150).nextPingRange()).isEqualTo(200);
        assertThat(preferences.withPingRange(200).nextPingRange()).isZero();
    }

    @Test
    void projectileTrailsAreShownByDefaultAndCanBeHidden() {
        assertThat(DuelPreferences.DEFAULTS.projectileTrails()).isTrue();
        assertThat(DuelPreferences.DEFAULTS.withProjectileTrails(false).projectileTrails()).isFalse();
        assertThat(DuelPreferences.DEFAULTS.withProjectileTrails(false).spectators()).isTrue();
    }
}

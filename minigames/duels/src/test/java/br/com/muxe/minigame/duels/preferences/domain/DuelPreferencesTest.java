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

    @Test
    void noChosenMissionModeMeansEveryMode() {
        DuelPreferences preferences = DuelPreferences.DEFAULTS;

        assertThat(preferences.missionMode("sumo")).isTrue();
        DuelPreferences bridge = preferences.toggleMissionMode("the_bridge");
        assertThat(bridge.missionMode("the_bridge")).isTrue();
        assertThat(bridge.missionMode("sumo")).isFalse();
        assertThat(bridge.toggleMissionMode("sumo").missionModes()).containsExactly("the_bridge", "sumo");
        assertThat(bridge.toggleMissionMode("the_bridge").missionMode("sumo")).isTrue();
    }

    @Test
    void missionModesSurviveTheirTextForm() {
        DuelPreferences preferences = DuelPreferences.DEFAULTS.toggleMissionMode("uhc").toggleMissionMode("sumo");

        assertThat(DuelPreferences.parseModes(preferences.modesText())).containsExactly("uhc", "sumo");
        assertThat(DuelPreferences.parseModes("")).isEmpty();
        assertThat(DuelPreferences.parseModes(" uhc, ,uhc")).containsExactly("uhc");
    }
}

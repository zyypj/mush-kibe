package br.com.muxe.minigame.duels.preferences;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.play.matchmaking.PingWindow;
import br.com.muxe.minigame.duels.preferences.domain.DuelPreferences;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

class MatchPreferencesTest {

    @Test
    void aPingRangeLimitsMatchmakingAroundThePlayerPing() {
        DuelPreferences ranged = DuelPreferences.DEFAULTS.withPingRange(100);

        assertThat(MatchPreferences.pingWindow(ranged, OptionalInt.of(42))).contains(new PingWindow(42, 100));
        assertThat(MatchPreferences.pingWindow(ranged, OptionalInt.empty())).isEmpty();
        assertThat(MatchPreferences.pingWindow(DuelPreferences.DEFAULTS, OptionalInt.of(42))).isEmpty();
    }

    @Test
    void withoutQuickPlayAVipChoosesTheMapAgainWhenThereIsMoreThanOne() {
        DuelPreferences slow = DuelPreferences.DEFAULTS.withQuickPlay(false);

        assertThat(MatchPreferences.choosesMapAgain(slow, true, 3)).isTrue();
        assertThat(MatchPreferences.choosesMapAgain(slow, false, 3)).isFalse();
        assertThat(MatchPreferences.choosesMapAgain(slow, true, 1)).isFalse();
        assertThat(MatchPreferences.choosesMapAgain(DuelPreferences.DEFAULTS, true, 3)).isFalse();
    }
}

package br.com.muxe.minigame.duels.preferences;

import br.com.muxe.core.bukkit.play.matchmaking.PingWindow;
import br.com.muxe.minigame.duels.preferences.domain.DuelPreferences;
import java.util.Optional;
import java.util.OptionalInt;

public final class MatchPreferences {

    private MatchPreferences() {
    }

    public static Optional<PingWindow> pingWindow(DuelPreferences preferences, OptionalInt ping) {
        if (preferences.pingRange() <= 0 || ping.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new PingWindow(ping.getAsInt(), preferences.pingRange()));
    }

    public static boolean choosesMapAgain(DuelPreferences preferences, boolean mayChooseMap, int arenas) {
        return !preferences.quickPlay() && mayChooseMap && arenas > 1;
    }
}

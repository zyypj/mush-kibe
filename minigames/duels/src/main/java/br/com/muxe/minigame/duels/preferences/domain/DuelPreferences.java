package br.com.muxe.minigame.duels.preferences.domain;

import java.util.List;
import java.util.Objects;

public record DuelPreferences(String chatFamily, boolean spectators, boolean quickPlay, int pingRange, boolean projectileTrails) {

    public static final List<Integer> PING_RANGES = List.of(0, 50, 100, 150, 200);
    public static final DuelPreferences DEFAULTS = new DuelPreferences("", true, true, 0, true);

    public DuelPreferences {
        Objects.requireNonNull(chatFamily, "chatFamily");
        if (pingRange < 0) {
            throw new IllegalArgumentException("The ping range cannot be negative");
        }
    }

    public DuelPreferences withChatFamily(String family) {
        return new DuelPreferences(family, spectators, quickPlay, pingRange, projectileTrails);
    }

    public DuelPreferences withSpectators(boolean value) {
        return new DuelPreferences(chatFamily, value, quickPlay, pingRange, projectileTrails);
    }

    public DuelPreferences withQuickPlay(boolean value) {
        return new DuelPreferences(chatFamily, spectators, value, pingRange, projectileTrails);
    }

    public DuelPreferences withPingRange(int value) {
        return new DuelPreferences(chatFamily, spectators, quickPlay, value, projectileTrails);
    }

    public DuelPreferences withProjectileTrails(boolean value) {
        return new DuelPreferences(chatFamily, spectators, quickPlay, pingRange, value);
    }

    public int nextPingRange() {
        int index = PING_RANGES.indexOf(pingRange);
        return PING_RANGES.get((index + 1) % PING_RANGES.size());
    }
}

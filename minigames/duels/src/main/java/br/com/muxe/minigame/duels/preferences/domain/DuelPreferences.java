package br.com.muxe.minigame.duels.preferences.domain;

import java.util.Objects;

public record DuelPreferences(String chatFamily, boolean spectators, boolean quickPlay, int pingRange) {

    public static final DuelPreferences DEFAULTS = new DuelPreferences("", true, true, 0);

    public DuelPreferences {
        Objects.requireNonNull(chatFamily, "chatFamily");
        if (pingRange < 0) {
            throw new IllegalArgumentException("The ping range cannot be negative");
        }
    }

    public DuelPreferences withChatFamily(String family) {
        return new DuelPreferences(family, spectators, quickPlay, pingRange);
    }

    public DuelPreferences withSpectators(boolean value) {
        return new DuelPreferences(chatFamily, value, quickPlay, pingRange);
    }

    public DuelPreferences withQuickPlay(boolean value) {
        return new DuelPreferences(chatFamily, spectators, value, pingRange);
    }

    public DuelPreferences withPingRange(int value) {
        return new DuelPreferences(chatFamily, spectators, quickPlay, value);
    }
}

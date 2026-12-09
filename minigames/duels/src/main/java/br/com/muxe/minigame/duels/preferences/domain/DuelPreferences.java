package br.com.muxe.minigame.duels.preferences.domain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public record DuelPreferences(String chatFamily, boolean spectators, boolean quickPlay, int pingRange, boolean projectileTrails, List<String> missionModes) {

    public static final List<Integer> PING_RANGES = List.of(0, 50, 100, 150, 200);
    public static final DuelPreferences DEFAULTS = new DuelPreferences("", true, true, 0, true, List.of());

    private static final String SEPARATOR = ",";

    public DuelPreferences {
        Objects.requireNonNull(chatFamily, "chatFamily");
        missionModes = List.copyOf(missionModes);
        if (pingRange < 0) {
            throw new IllegalArgumentException("The ping range cannot be negative");
        }
    }

    public DuelPreferences(String chatFamily, boolean spectators, boolean quickPlay, int pingRange, boolean projectileTrails) {
        this(chatFamily, spectators, quickPlay, pingRange, projectileTrails, List.of());
    }

    public static List<String> parseModes(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return Arrays.stream(text.split(SEPARATOR)).map(String::trim).filter(mode -> !mode.isEmpty()).distinct().toList();
    }

    public String modesText() {
        return String.join(SEPARATOR, missionModes);
    }

    public DuelPreferences withChatFamily(String family) {
        return new DuelPreferences(family, spectators, quickPlay, pingRange, projectileTrails, missionModes);
    }

    public DuelPreferences withSpectators(boolean value) {
        return new DuelPreferences(chatFamily, value, quickPlay, pingRange, projectileTrails, missionModes);
    }

    public DuelPreferences withQuickPlay(boolean value) {
        return new DuelPreferences(chatFamily, spectators, value, pingRange, projectileTrails, missionModes);
    }

    public DuelPreferences withPingRange(int value) {
        return new DuelPreferences(chatFamily, spectators, quickPlay, value, projectileTrails, missionModes);
    }

    public DuelPreferences withProjectileTrails(boolean value) {
        return new DuelPreferences(chatFamily, spectators, quickPlay, pingRange, value, missionModes);
    }

    public DuelPreferences toggleMissionMode(String family) {
        List<String> modes = new ArrayList<>(missionModes);
        if (!modes.remove(family)) {
            modes.add(family);
        }
        return new DuelPreferences(chatFamily, spectators, quickPlay, pingRange, projectileTrails, modes);
    }

    public boolean missionMode(String family) {
        return missionModes.isEmpty() || missionModes.contains(family);
    }

    public int nextPingRange() {
        int index = PING_RANGES.indexOf(pingRange);
        return PING_RANGES.get((index + 1) % PING_RANGES.size());
    }
}

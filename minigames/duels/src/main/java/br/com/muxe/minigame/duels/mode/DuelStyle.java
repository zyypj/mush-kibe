package br.com.muxe.minigame.duels.mode;

import java.util.Arrays;
import java.util.Locale;

public enum DuelStyle {
    LAST_STANDING("last-standing"),
    BRIDGE("bridge"),
    SUMO("sumo"),
    BOXING("boxing"),
    BEDS("beds"),
    LIVES("lives"),
    POINTS("points"),
    SKY_WARS("sky-wars");

    private final String id;

    DuelStyle(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static DuelStyle find(String id) {
        String wanted = id.toLowerCase(Locale.ROOT);
        return Arrays.stream(values()).filter(style -> style.id.equals(wanted)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Unknown duel style " + id + ", use one of " + Arrays.stream(values()).map(DuelStyle::id).toList()));
    }

    public boolean respawns() {
        return this == BRIDGE || this == BEDS || this == LIVES || this == POINTS;
    }
}

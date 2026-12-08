package br.com.muxe.minigame.duels.stats.domain;

import java.util.Arrays;
import java.util.Optional;

public enum TopCategory {
    WINS("vitorias"),
    LEVEL("nivel"),
    WINSTREAK("winstreak");

    private final String id;

    TopCategory(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static Optional<TopCategory> fromId(String id) {
        return Arrays.stream(values()).filter(category -> category.id.equals(id)).findFirst();
    }
}

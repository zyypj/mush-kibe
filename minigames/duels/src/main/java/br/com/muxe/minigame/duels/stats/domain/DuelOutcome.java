package br.com.muxe.minigame.duels.stats.domain;

import java.util.Objects;
import java.util.UUID;

public record DuelOutcome(UUID playerId, String mode, String family, long kills, long deaths, long goals, DuelResult result, long xp) {

    public DuelOutcome {
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(result, "result");
        if (mode == null || mode.isBlank() || family == null || family.isBlank()) {
            throw new IllegalArgumentException("A duel outcome needs a mode and a family");
        }
        if (kills < 0 || deaths < 0 || goals < 0 || xp < 0) {
            throw new IllegalArgumentException("Duel outcome counters cannot be negative");
        }
    }
}

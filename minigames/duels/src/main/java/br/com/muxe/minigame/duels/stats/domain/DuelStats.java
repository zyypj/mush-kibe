package br.com.muxe.minigame.duels.stats.domain;

import java.util.Map;

public record DuelStats(Map<String, DuelCounters> families, Map<String, DuelCounters> modes) {

    public static final DuelStats EMPTY = new DuelStats(Map.of(), Map.of());

    public DuelStats {
        families = Map.copyOf(families);
        modes = Map.copyOf(modes);
    }

    public DuelCounters family(String id) {
        return families.getOrDefault(id, DuelCounters.ZERO);
    }

    public DuelCounters mode(String id) {
        return modes.getOrDefault(id, DuelCounters.ZERO);
    }
}

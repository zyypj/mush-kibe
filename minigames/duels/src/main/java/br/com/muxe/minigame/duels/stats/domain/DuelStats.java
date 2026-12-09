package br.com.muxe.minigame.duels.stats.domain;

import java.util.Map;

public record DuelStats(Map<String, DuelCounters> families, Map<String, DuelCounters> modes, long storedXp) {

    public static final DuelStats EMPTY = new DuelStats(Map.of(), Map.of(), 0);

    public DuelStats {
        families = Map.copyOf(families);
        modes = Map.copyOf(modes);
        if (storedXp < 0) {
            throw new IllegalArgumentException("The stored XP cannot be negative");
        }
    }

    public DuelStats(Map<String, DuelCounters> families, Map<String, DuelCounters> modes) {
        this(families, modes, 0);
    }

    public DuelCounters family(String id) {
        return families.getOrDefault(id, DuelCounters.ZERO);
    }

    public DuelCounters mode(String id) {
        return modes.getOrDefault(id, DuelCounters.ZERO);
    }

    public DuelStats withStoredXp(long xp) {
        return new DuelStats(families, modes, xp);
    }
}

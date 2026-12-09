package br.com.muxe.core.common.stats.domain;

import java.util.Map;

public record DuelsTotals(Map<String, DuelsCounters> families, Map<String, DuelsCounters> modes) {

    public static final DuelsTotals EMPTY = new DuelsTotals(Map.of(), Map.of());

    public DuelsTotals {
        families = Map.copyOf(families);
        modes = Map.copyOf(modes);
    }

    public DuelsCounters family(String id) {
        return families.getOrDefault(id, DuelsCounters.ZERO);
    }

    public DuelsCounters mode(String id) {
        return modes.getOrDefault(id, DuelsCounters.ZERO);
    }
}

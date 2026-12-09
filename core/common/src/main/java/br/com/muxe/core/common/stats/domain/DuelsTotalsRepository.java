package br.com.muxe.core.common.stats.domain;

import java.util.UUID;

public interface DuelsTotalsRepository {

    DuelsTotals totals(UUID playerId);
}

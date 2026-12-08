package br.com.muxe.minigame.duels.stats.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DuelCountersTest {

    private static final UUID PLAYER = UUID.randomUUID();
    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");

    @Test
    void winsBuildAStreakThatALossResetsAndADrawKeeps() {
        DuelCounters counters = DuelCounters.ZERO
            .plus(outcome(DuelResult.WIN))
            .plus(outcome(DuelResult.WIN))
            .plus(outcome(DuelResult.DRAW));

        assertThat(counters.winstreak()).isEqualTo(2);
        assertThat(counters.games()).isEqualTo(3);

        DuelCounters lost = counters.plus(outcome(DuelResult.LOSS));

        assertThat(lost.winstreak()).isZero();
        assertThat(lost.bestWinstreak()).isEqualTo(2);
        assertThat(lost.wins()).isEqualTo(2);
        assertThat(lost.losses()).isEqualTo(1);
        assertThat(lost.goals()).isEqualTo(4);
        assertThat(lost.xp()).isEqualTo(40);
        assertThat(lost.plusXp(5).xp()).isEqualTo(45);
    }

    @Test
    void aDuelTouchesEveryPeriodOfItsFamilyAndTheDayAndTotalOfItsMode() {
        Instant wednesday = Instant.parse("2026-11-04T15:00:00Z");

        List<StatsSlot> slots = StatsSlot.touchedBy(outcome(DuelResult.WIN), wednesday, SAO_PAULO);

        assertThat(slots).containsExactly(
            new StatsSlot(StatsScope.FAMILY, "the_bridge", StatsPeriod.DAILY, LocalDate.of(2026, 11, 4)),
            new StatsSlot(StatsScope.FAMILY, "the_bridge", StatsPeriod.WEEKLY, LocalDate.of(2026, 11, 2)),
            new StatsSlot(StatsScope.FAMILY, "the_bridge", StatsPeriod.MONTHLY, LocalDate.of(2026, 11, 1)),
            new StatsSlot(StatsScope.FAMILY, "the_bridge", StatsPeriod.TOTAL, StatsPeriod.TOTAL_START),
            new StatsSlot(StatsScope.MODE, "the_bridge_2v2", StatsPeriod.DAILY, LocalDate.of(2026, 11, 4)),
            new StatsSlot(StatsScope.MODE, "the_bridge_2v2", StatsPeriod.TOTAL, StatsPeriod.TOTAL_START)
        );
    }

    @Test
    void outcomesRefuseNegativeCounters() {
        assertThatThrownBy(() -> new DuelOutcome(PLAYER, "sumo", "sumo", -1, 0, 0, DuelResult.WIN, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new DuelOutcome(PLAYER, "", "sumo", 0, 0, 0, DuelResult.WIN, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThat(StatsPeriod.fromId("semanal")).contains(StatsPeriod.WEEKLY);
        assertThat(TopCategory.fromId("nivel")).contains(TopCategory.LEVEL);
    }

    private static DuelOutcome outcome(DuelResult result) {
        return new DuelOutcome(PLAYER, "the_bridge_2v2", "the_bridge", 1, 1, 1, result, 10);
    }
}

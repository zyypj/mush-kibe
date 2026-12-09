package br.com.muxe.minigame.duels.mission;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;

class MissionTotalsTest {

    @Test
    void aMatchReportsItsNumbersForTheFamilyAndTheMinutesForEveryMode() {
        Map<String, Long> totals = MissionTotals.of("the_bridge", new MissionTotals.Numbers(false, false, 3, 41, 2, 0, 30, 7, 0, 150, 4));

        assertThat(totals).containsOnly(
            Map.entry("THE_BRIDGE:KILLS", 3L),
            Map.entry("THE_BRIDGE:DAMAGE", 41L),
            Map.entry("THE_BRIDGE:GOALS", 2L),
            Map.entry("THE_BRIDGE:BLOCKS", 30L),
            Map.entry("THE_BRIDGE:ARROWS", 7L),
            Map.entry("THE_BRIDGE:MINUTES", 2L),
            Map.entry("ANY:MINUTES", 2L));
    }

    @Test
    void theEndCountsTheWinTheStreakAndRoundsTheMinutes() {
        Map<String, Long> won = MissionTotals.of("sumo", new MissionTotals.Numbers(true, true, 1, 0, 0, 0, 0, 0, 0, 150, 4));
        Map<String, Long> lost = MissionTotals.of("sumo", new MissionTotals.Numbers(true, false, 0, 0, 0, 0, 0, 0, 0, 20, 4));

        assertThat(won).containsEntry("SUMO:WINS", 1L).containsEntry("ANY:WIN_STREAK", 5L).containsEntry("SUMO:MINUTES", 3L);
        assertThat(lost).doesNotContainKeys("SUMO:WINS", "ANY:WIN_STREAK", "SUMO:MINUTES");
    }
}

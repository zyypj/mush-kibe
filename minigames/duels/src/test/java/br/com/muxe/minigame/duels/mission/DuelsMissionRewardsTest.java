package br.com.muxe.minigame.duels.mission;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.common.mission.domain.Mission;
import br.com.muxe.core.common.mission.domain.MissionCadence;
import br.com.muxe.core.common.mission.domain.MissionGoal;
import br.com.muxe.minigame.duels.stats.application.InMemoryDuelsStatsRepository;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DuelsMissionRewardsTest {

    @Test
    void familyXpGoesToTheFamilyAndAnyModeXpIsStored() {
        InMemoryDuelsStatsRepository stats = new InMemoryDuelsStatsRepository();
        UUID player = UUID.randomUUID();
        List<Mission> completed = List.of(
            new Mission("the_bridge-bingo", MissionCadence.DAILY, DuelsGoal.GOALS.goal("the_bridge"), 25, 200, 0),
            new Mission("imparavel", MissionCadence.WEEKLY, DuelsGoal.WIN_STREAK.goal(DuelsGoal.ANY), 5, 500, 15),
            new Mission("complecionista", MissionCadence.CREDIT_PATH, MissionGoal.WEEKLY_MISSIONS, 5, 0, 15));

        new DuelsMissionRewards(stats, ZoneId.of("America/Sao_Paulo")).grant(player, completed, Instant.parse("2026-12-08T12:00:00Z"));

        assertThat(stats.familyXp.get(player)).isEqualTo(Map.of("the_bridge", 200L));
        assertThat(stats.storedXp(player)).isEqualTo(500);
    }
}

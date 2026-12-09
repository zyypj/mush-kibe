package br.com.muxe.minigame.duels.mission;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.common.mission.domain.MissionGoal;
import org.junit.jupiter.api.Test;

class DuelsGoalTest {

    @Test
    void aGoalBelongsToAFamilyOrToEveryMode() {
        assertThat(DuelsGoal.KILLS.id("the_bridge")).isEqualTo("THE_BRIDGE:KILLS");
        assertThat(DuelsGoal.find("THE_BRIDGE:KILLS")).contains(new MissionGoal("THE_BRIDGE:KILLS", false));
        assertThat(DuelsGoal.find("ANY:WIN_STREAK")).contains(new MissionGoal("ANY:WIN_STREAK", true));
        assertThat(DuelsGoal.family("THE_BRIDGE:KILLS")).contains("the_bridge");
        assertThat(DuelsGoal.family("ANY:MINUTES")).isEmpty();
    }

    @Test
    void unknownGoalsAreNotFound() {
        assertThat(DuelsGoal.find("THE_BRIDGE:DANCE")).isEmpty();
        assertThat(DuelsGoal.find("KILLS")).isEmpty();
        assertThat(DuelsGoal.family("WEEKLY_MISSIONS")).isEmpty();
    }
}

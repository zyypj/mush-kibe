package br.com.muxe.minigame.duels.game;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.minigame.engine.team.TeamColor;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class GameLogicTest {

    @Test
    void theTeamWithTheMostPointsLeadsAndATieHasNoLeader() {
        TeamTally goals = new TeamTally(List.of(TeamColor.AZUL, TeamColor.VERMELHO));

        assertThat(goals.leader()).isEmpty();
        goals.add(TeamColor.AZUL, 1);
        assertThat(goals.leader()).contains(TeamColor.AZUL);
        assertThat(goals.add(TeamColor.VERMELHO, 1)).isEqualTo(1);
        assertThat(goals.leader()).isEmpty();
        assertThat(goals.of(TeamColor.VERDE)).isZero();
    }

    @Test
    void livesRunOutOneByOne() {
        UUID player = UUID.randomUUID();
        Lives lives = new Lives(3, List.of(player));

        assertThat(lives.lastLife(player)).isFalse();
        assertThat(lives.lose(player)).isEqualTo(2);
        assertThat(lives.lose(player)).isEqualTo(1);
        assertThat(lives.lastLife(player)).isTrue();
        assertThat(lives.lose(player)).isZero();
        assertThat(lives.lose(player)).isZero();
    }

    @Test
    void aSoupHealsThreeAndAHalfHeartsUpToTheMaximum() {
        assertThat(Soups.worthDrinking(20, 20)).isFalse();
        assertThat(Soups.healed(10, 20)).isEqualTo(17);
        assertThat(Soups.healed(16, 20)).isEqualTo(20);
    }

    @Test
    void theTimeLimitCountsDownOnlyWhenThereIsOne() {
        TimeLimit limit = new TimeLimit(180);

        assertThat(limit.left(30)).isEqualTo(150);
        assertThat(limit.over(179)).isFalse();
        assertThat(limit.over(180)).isTrue();
        assertThat(new TimeLimit(0).over(10_000)).isFalse();
    }
}

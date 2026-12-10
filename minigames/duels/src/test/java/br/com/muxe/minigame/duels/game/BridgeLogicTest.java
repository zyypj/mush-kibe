package br.com.muxe.minigame.duels.game;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.common.stats.domain.DuelsLevels;
import br.com.muxe.minigame.engine.team.TeamColor;
import java.util.List;
import org.junit.jupiter.api.Test;

class BridgeLogicTest {

    private static final String FORMAT = "{color}[{letter}] &r{color}{filled}&7{empty}";

    @Test
    void goalDotsFillOneDotPerGoalInTheTeamColour() {
        assertThat(GoalDots.line(FORMAT, "&c", 'V', 0, 5)).isEqualTo("&c[V] &r&c&7⬤⬤⬤⬤⬤");
        assertThat(GoalDots.line(FORMAT, "&9", 'A', 1, 5)).isEqualTo("&9[A] &r&9⬤&7⬤⬤⬤⬤");
        assertThat(GoalDots.line(FORMAT, "&9", 'A', 7, 5)).isEqualTo("&9[A] &r&9⬤⬤⬤⬤⬤&7");
    }

    @Test
    void theModeIsWrittenAsTheTeamSizeOfEveryTeam() {
        assertThat(TeamFormat.of(2, 1)).isEqualTo("1v1");
        assertThat(TeamFormat.of(2, 4)).isEqualTo("4v4");
        assertThat(TeamFormat.of(4, 1)).isEqualTo("1v1v1v1");
    }

    @Test
    void theScoreFollowsTheConfiguredOrderAndKeepsTheOtherTeamsAfter() {
        List<TeamColor> teams = List.of(TeamColor.AZUL, TeamColor.VERMELHO, TeamColor.ROSA);

        assertThat(ScoreOrder.of(teams, List.of("vermelho", "azul", "verde", "nada")))
            .containsExactly(TeamColor.VERMELHO, TeamColor.AZUL, TeamColor.ROSA);
        assertThat(ScoreOrder.of(teams, List.of())).containsExactly(TeamColor.AZUL, TeamColor.VERMELHO, TeamColor.ROSA);
    }

    @Test
    void theArrowCooldownEmptiesTheXpBarAndCountsTheWholeSecondsLeft() {
        ArrowCooldown cooldown = new ArrowCooldown(70);

        assertThat(cooldown.enabled()).isTrue();
        assertThat(cooldown.progress(70)).isEqualTo(1f);
        assertThat(cooldown.progress(35)).isEqualTo(0.5f);
        assertThat(cooldown.level(69)).isEqualTo(3);
        assertThat(cooldown.level(59)).isEqualTo(2);
        assertThat(cooldown.level(19)).isZero();
        assertThat(new ArrowCooldown(0).enabled()).isFalse();
        assertThat(new ArrowCooldown(0).progress(10)).isZero();
    }

    @Test
    void theLevelBarHasFiftyPiecesFilledByTheProgressIntoTheLevel() {
        assertThat(LevelBar.of(new DuelsLevels.Progress(20, 1232, 1500))).isEqualTo("&a" + "|".repeat(41) + "&7" + "|".repeat(9));
        assertThat(LevelBar.of(new DuelsLevels.Progress(0, 0, 500))).isEqualTo("&a&7" + "|".repeat(50));
    }
}

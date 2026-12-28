package br.com.muxe.minigame.duels.arena;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.muxe.minigame.engine.setup.Point;
import br.com.muxe.minigame.engine.setup.StepKind;
import br.com.muxe.minigame.engine.team.TeamColor;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

class RegionTest {

    @Test
    void aRegionHoldsEveryBlockBetweenItsCornersInAnyOrder() {
        Region goal = Region.of(List.of(new Point(10.7, 60, -3.2, 0, 0), new Point(6.1, 58, -7.9, 0, 0)));

        assertThat(goal).isEqualTo(new Region(6, 58, -8, 10, 60, -4));
        assertThat(goal.contains(8, 59, -5)).isTrue();
        assertThat(goal.contains(11, 59, -5)).isFalse();
        assertThat(goal.contains(8, 61, -5)).isFalse();
    }

    @Test
    void aRegionListsEveryBlockInside() {
        Region cage = new Region(0, 10, 0, 1, 11, 2);

        assertThat(cage.blocks()).hasSize(12).contains(Point.block(0, 10, 0), Point.block(1, 11, 2)).doesNotContain(Point.block(2, 10, 0));
    }

    @Test
    void aBridgeArenaMayDrawACageForEachTeamThatNobodyCanBuildIn() {
        DuelsArena arena = new DuelsArena("casa", "Casa", "the_bridge", null, Point.block(0, 100, 0), List.of(), Point.block(0, 100, 0), 0,
            OptionalInt.empty(), Map.of(TeamColor.AZUL, Point.block(40, 105, 8)), Map.of(), Map.of(TeamColor.AZUL, new Region(38, 104, 6, 42, 109, 10)),
            Map.of(), Optional.empty());

        assertThat(arena.cage(TeamColor.AZUL)).contains(new Region(38, 104, 6, 42, 109, 10));
        assertThat(arena.cage(TeamColor.VERMELHO)).isEmpty();
        assertThat(arena.inCage(40, 104, 8)).isTrue();
        assertThat(arena.inCage(40, 103, 8)).isFalse();
        assertThat(DuelsSchema.CAGE.isRequired()).isFalse();
        assertThat(DuelsSchema.CAGE.perTeam()).isTrue();
        assertThat(DuelsSchema.CAGE.kind()).isEqualTo(StepKind.REGION);
    }

    @Test
    void blocksNearAGoalOrASpawnAreProtectedWithinTheirRadius() {
        DuelsArena arena = new DuelsArena("casa", "Casa", "the_bridge", null, Point.block(0, 100, 0), List.of(), Point.block(0, 100, 0), 0,
            OptionalInt.empty(), Map.of(TeamColor.AZUL, Point.block(40, 105, 8)),
            Map.of(TeamColor.AZUL, new BridgeGoal(new Region(36, 90, 7, 38, 93, 9), new Point(37.5, 96.3, 8.5, 0, 0))), Map.of(), Map.of(), Optional.empty());

        assertThat(arena.nearGoal(43, 98, 14, 5)).isTrue();
        assertThat(arena.nearGoal(44, 93, 8, 5)).isFalse();
        assertThat(arena.nearGoal(37, 99, 8, 5)).isFalse();
        assertThat(arena.nearGoal(37, 94, 8, 0)).isFalse();
        assertThat(arena.nearSpawn(43, 102, 11, 3)).isTrue();
        assertThat(arena.nearSpawn(44, 105, 8, 3)).isFalse();
        assertThat(arena.nearSpawn(40, 109, 8, 3)).isFalse();
        assertThat(new Region(0, 0, 0, 1, 1, 1).grow(2)).isEqualTo(new Region(-2, -2, -2, 3, 3, 3));
    }

    @Test
    void aRegionNeedsTwoCorners() {
        assertThatThrownBy(() -> Region.of(List.of(new Point(0, 0, 0, 0, 0)))).isInstanceOf(IllegalArgumentException.class);
    }
}

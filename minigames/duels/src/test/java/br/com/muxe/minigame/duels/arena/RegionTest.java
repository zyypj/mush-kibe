package br.com.muxe.minigame.duels.arena;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.muxe.minigame.engine.setup.Point;
import java.util.List;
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
    void aRegionNeedsTwoCorners() {
        assertThatThrownBy(() -> Region.of(List.of(new Point(0, 0, 0, 0, 0)))).isInstanceOf(IllegalArgumentException.class);
    }
}

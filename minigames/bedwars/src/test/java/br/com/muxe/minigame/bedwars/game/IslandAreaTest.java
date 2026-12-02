package br.com.muxe.minigame.bedwars.game;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import org.junit.jupiter.api.Test;

class IslandAreaTest {

    private static final IslandShape SHAPE = new IslandShape(0, 0, 3, 2, 19, new byte[]{1, 1, 1, 0, 0, 3});
    private static final IslandArea AREA = IslandArea.of(SHAPE, new IslandArea.Bounds(1, 5, 2), 1000, -500);

    @Test
    void theBaseIsTheIslandColumnsAndTheirMarginMovedToTheRoomCell() {
        assertThat(AREA.contains(1000.5, 20, -499.5)).isTrue();
        assertThat(AREA.contains(1001.5, 20, -498.5)).isTrue();
        assertThat(AREA.contains(999.2, 20, -500.8)).isTrue();
        assertThat(AREA.contains(998.9, 20, -499.5)).isFalse();
        assertThat(AREA.contains(1003.5, 20, -497.5)).isTrue();
        assertThat(AREA.contains(1004.5, 20, -499.5)).isFalse();
        assertThat(AREA.contains(0.5, 20, 0.5)).isFalse();
    }

    @Test
    void theBaseGoesFromBelowTheLowestBlockToAboveTheHighestOne() {
        assertThat(AREA.contains(1000.5, 17, -499.5)).isTrue();
        assertThat(AREA.contains(1000.5, 16.9, -499.5)).isFalse();
        assertThat(AREA.contains(1000.5, 27, -499.5)).isTrue();
        assertThat(AREA.contains(1000.5, 27.5, -499.5)).isFalse();
    }

    @Test
    void particlesAppearAboveTheGroundOfTheIslandColumns() {
        Random random = new Random(3);

        assertThat(AREA.columns()).isEqualTo(4);
        for (int index = 0; index < 100; index++) {
            IslandArea.Spot spot = AREA.random(random, 4.5);
            assertThat(spot.x()).isBetween(1000.0, 1003.0);
            assertThat(spot.z()).isBetween(-500.0, -498.0);
            boolean high = spot.x() >= 1002;
            assertThat(spot.y()).isBetween(high ? 22.0 : 20.0, high ? 26.5 : 24.5);
        }
    }
}

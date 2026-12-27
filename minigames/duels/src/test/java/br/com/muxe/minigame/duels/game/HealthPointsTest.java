package br.com.muxe.minigame.duels.game;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import br.com.muxe.minigame.duels.mode.FamilyRules.Points;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class HealthPointsTest {

    private final UUID player = UUID.nameUUIDFromBytes("tadeu".getBytes());
    private final HealthPoints points = new HealthPoints(new Points(50, 1, 10));

    @Test
    void aHitTakesOnePointAndAFallTakesTen() {
        assertThat(points.of(player)).isEqualTo(50);
        assertThat(points.hit(player)).isEqualTo(49);
        assertThat(points.fall(player)).isEqualTo(39);
        assertThat(points.of(player)).isEqualTo(39);
    }

    @Test
    void theHealthBarIsTheShareOfPointsLeft() {
        hits(7);
        assertThat(points.health(player)).isCloseTo(17.2, within(0.001));
        hits(25);
        assertThat(points.health(player)).isCloseTo(7.2, within(0.001));
        hits(17);
        assertThat(points.health(player)).isCloseTo(0.4, within(0.001));
    }

    @Test
    void theNextFallIsTheLastFromTenPointsDown() {
        hits(39);
        assertThat(points.nextFallIsTheLast(player)).isFalse();
        hits(1);
        assertThat(points.nextFallIsTheLast(player)).isTrue();
    }

    @Test
    void thePointsNeverGoBelowZeroAndTheBarNeverReachesIt() {
        hits(49);
        assertThat(points.fall(player)).isZero();
        assertThat(points.health(player)).isPositive();
    }

    @Test
    void aStrongerHitDuringTheImmunityTakesNoPoint() {
        assertThat(HealthPoints.lands(0, 20)).isTrue();
        assertThat(HealthPoints.lands(10, 20)).isTrue();
        assertThat(HealthPoints.lands(11, 20)).isFalse();
    }

    private void hits(int amount) {
        for (int hit = 0; hit < amount; hit++) {
            points.hit(player);
        }
    }
}

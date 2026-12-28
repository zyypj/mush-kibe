package br.com.muxe.minigame.duels.game.blocksumo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.data.Offset.offset;

import br.com.muxe.minigame.duels.arena.Region;
import br.com.muxe.minigame.engine.setup.Point;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class BlockSumoLogicTest {

    private static final UUID RED = UUID.nameUUIDFromBytes("red".getBytes());
    private static final UUID BLUE = UUID.nameUUIDFromBytes("blue".getBytes());

    @Test
    void theBonusItemComesEveryThirtyOneSecondsAndTheClockShowsTheThirtyInBetween() {
        ItemClock clock = new ItemClock(30);

        assertThat(IntStream.rangeClosed(0, 130).filter(clock::due)).containsExactly(31, 62, 93, 124);
        assertThat(clock.left(0)).isEqualTo(30);
        assertThat(clock.left(21)).isEqualTo(9);
        assertThat(clock.left(30)).isZero();
        assertThat(clock.left(31)).isEqualTo(30);
        assertThat(new ItemClock(0).enabled()).isFalse();
        assertThat(new ItemClock(0).due(10)).isFalse();
    }

    @Test
    void theSpecialItemIsAnnouncedAsRecordedBeforeItsSixtyFirstSecond() {
        ItemClock clock = new ItemClock(60);

        assertThat(IntStream.rangeClosed(1, 122).filter(clock::warns)).containsExactly(46, 51, 56, 57, 58, 59, 60, 107, 112, 117, 118, 119, 120, 121);
        assertThat(clock.untilDue(46)).isEqualTo(15);
        assertThat(clock.untilDue(60)).isEqualTo(1);
        assertThat(clock.due(61)).isTrue();
        assertThat(clock.due(122)).isTrue();
    }

    @Test
    void whoeverStandsOnTheGoldForThirtySecondsWins() {
        GoldHold hold = new GoldHold(30);

        hold.tick(List.of(RED));
        assertThat(hold.left(",")).isEqualTo("29,9");
        assertThat(hold.holder()).contains(RED);

        tick(hold, 598, RED);
        assertThat(hold.won()).isFalse();

        hold.tick(List.of(RED));
        assertThat(hold.won()).isTrue();
        assertThat(hold.left(",")).isEqualTo("0,0");
    }

    @Test
    void leavingTheGoldStartsOverAndAnotherPlayerTakesItsOwnTime() {
        GoldHold hold = new GoldHold(30);
        tick(hold, 100, RED);

        hold.tick(List.of());
        assertThat(hold.holder()).isEmpty();
        assertThat(hold.heldTicks()).isZero();

        tick(hold, 40, RED);
        hold.tick(List.of(BLUE));
        assertThat(hold.holder()).contains(BLUE);
        assertThat(hold.heldTicks()).isEqualTo(1);
    }

    @Test
    void twoPlayersOnTheGoldStopTheTimeOfTheHolder() {
        GoldHold hold = new GoldHold(30);
        tick(hold, 100, RED);

        assertThat(hold.tick(List.of(RED, BLUE))).isFalse();
        assertThat(hold.heldTicks()).isEqualTo(100);

        hold.tick(List.of(RED));
        assertThat(hold.heldTicks()).isEqualTo(101);

        hold.tick(List.of(BLUE, RED));
        hold.tick(List.of(BLUE));
        assertThat(hold.holder()).contains(BLUE);
        assertThat(hold.heldTicks()).isEqualTo(1);
    }

    @Test
    void theJackhammerBreaksFiveByFiveInARippleAndLastsThreeSwings() {
        List<Jackhammer.Step> steps = Jackhammer.ripple();

        assertThat(steps).hasSize(125).contains(new Jackhammer.Step(0, 0, 0, 0), new Jackhammer.Step(1, 0, 0, 3), new Jackhammer.Step(1, 1, 0, 6),
            new Jackhammer.Step(2, 0, 0, 9), new Jackhammer.Step(2, 2, 2, 9));
        assertThat(Jackhammer.breaks(0, 131)).isFalse();
        assertThat(Jackhammer.breaks(44, 131)).isFalse();
        assertThat(Jackhammer.breaks(88, 131)).isTrue();
    }

    @Test
    void theBlockadeCoversFiveBlocksAroundThePlayerFromTheFloorUp() {
        BlockZone zone = BlockZone.around(8, 37, 8);

        assertThat(zone.region()).isEqualTo(new Region(6, 36, 6, 10, 40, 10));
        assertThat(zone.contains(6, 36, 10)).isTrue();
        assertThat(zone.contains(5, 37, 8)).isFalse();
        assertThat(zone.contains(8, 41, 8)).isFalse();
        assertThat(zone.walls()).hasSize(120).contains(new Point(6, 36, 6, 0, 0), new Point(11, 41, 11, 0, 0)).doesNotContain(new Point(8, 37, 8, 0, 0));
    }

    @Test
    void theParticlesTurnEighteenDegreesPerTickAroundTheirCentre() {
        ParticleRing ring = new ParticleRing(0.6);

        assertThat(ring.x(0)).isEqualTo(0.6);
        assertThat(ring.z(5)).isCloseTo(0.6, offset(1e-9));
        assertThat(ring.x(20)).isCloseTo(0.6, offset(1e-9));
    }

    private static void tick(GoldHold hold, int times, UUID player) {
        for (int tick = 0; tick < times; tick++) {
            hold.tick(List.of(player));
        }
    }
}

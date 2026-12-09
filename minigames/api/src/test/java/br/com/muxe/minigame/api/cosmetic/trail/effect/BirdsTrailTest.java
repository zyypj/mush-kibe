package br.com.muxe.minigame.api.cosmetic.trail.effect;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Slot;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.StandStyle;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import br.com.muxe.minigame.api.cosmetic.animation.BirdsFinalKill;
import br.com.muxe.minigame.api.cosmetic.animation.RecordingStage;
import br.com.muxe.minigame.api.cosmetic.animation.RecordingStage.FakeActor;
import br.com.muxe.minigame.api.cosmetic.trail.Flight;
import br.com.muxe.minigame.api.cosmetic.trail.ProjectileKind;
import java.util.List;
import java.util.SplittableRandom;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class BirdsTrailTest {

    private static final Vec HERE = new Vec(10.6, 20.6, 20.0);
    private static final Vec VELOCITY = new Vec(1.25, 0.48, -0.3);

    private static Flight flight(int age) {
        return new Flight(HERE.add(VELOCITY.x() * age, VELOCITY.y() * age, VELOCITY.z() * age), VELOCITY, age, ProjectileKind.SNOWBALL);
    }

    @Test
    void itIsThePassarinhosTrail() {
        assertThat(BirdsTrail.PASSARINHOS.id()).isEqualTo("passarinhos");
        assertThat(BirdsTrail.PASSARINHOS.linger()).isEqualTo(6);
    }

    @Test
    void threeTicksOfTenDustPacketsInOneColorThenAGap() {
        TrailRecorder recorder = new TrailRecorder();

        IntStream.range(0, 3).forEach(age -> BirdsTrail.PASSARINHOS.tick(flight(age), recorder.stage, new SplittableRandom(age)));

        assertThat(recorder.particles).hasSize(30).containsOnly(
            new TrailRecorder.Puff("REDSTONE", flight(0).position(), 0, ColorCycleTrail.rgb(209, 56, 47), 1, List.of()),
            new TrailRecorder.Puff("REDSTONE", flight(1).position(), 0, ColorCycleTrail.rgb(209, 56, 47), 1, List.of()),
            new TrailRecorder.Puff("REDSTONE", flight(2).position(), 0, ColorCycleTrail.rgb(209, 56, 47), 1, List.of()));
    }

    @Test
    void theColorGoesRedBlueYellowSkyAndStartsOver() {
        assertThat(IntStream.of(0, 4, 8, 12, 16, 21).mapToObj(BirdsTrail::color).toList()).containsExactly(
            ColorCycleTrail.rgb(209, 56, 47),
            ColorCycleTrail.rgb(86, 127, 196),
            ColorCycleTrail.rgb(254, 220, 93),
            ColorCycleTrail.rgb(100, 151, 233),
            ColorCycleTrail.rgb(209, 56, 47),
            ColorCycleTrail.rgb(86, 127, 196));
    }

    @Test
    void theFourBirdsPerchInTurnInTheGapsAndThenOnlyDustFollows() {
        RecordingStage stage = new RecordingStage(block -> false);

        IntStream.range(0, 40).forEach(age -> BirdsTrail.PASSARINHOS.tick(flight(age), stage, new SplittableRandom(age)));

        assertThat(stage.actors).hasSize(4);
        assertThat(stage.actors).extracting(actor -> actor.skulls.get(Slot.HELMET)).containsExactlyElementsOf(BirdsFinalKill.BIRDS.stream().map(BirdsFinalKill.Bird::texture).toList());
        assertThat(stage.actors).extracting(actor -> actor.position).containsExactly(
            flight(3).position().add(0, -0.94, 0),
            flight(7).position().add(0, -0.94, 0),
            flight(11).position().add(0, -0.94, 0),
            flight(15).position().add(0, -0.94, 0));
        assertThat(stage.actors).allSatisfy(actor -> {
            assertThat(actor.type).isEqualTo("ArmorStand");
            assertThat(actor.style).isEqualTo(StandStyle.HIDDEN_SMALL);
            assertThat(actor.pose.head().x()).isCloseTo(20.48, within(0.02));
        });
        assertThat(stage.particles).containsEntry("REDSTONE", 300);
    }

    @Test
    void eachBirdLeavesSixTicksAfterPerching() {
        RecordingStage stage = new RecordingStage(block -> false);

        IntStream.rangeClosed(0, 8).forEach(age -> BirdsTrail.PASSARINHOS.tick(flight(age), stage, new SplittableRandom(age)));
        assertThat(stage.actors).extracting(FakeActor::removed).containsExactly(false, false);

        BirdsTrail.PASSARINHOS.tick(flight(9), stage, new SplittableRandom(9));

        assertThat(stage.actors).extracting(FakeActor::removed).containsExactly(true, false);
    }

    @Test
    void theBirdsFaceTheWayTheProjectileFlies() {
        assertThat(BirdsTrail.yaw(new Vec(0.302, 1.05, -2.392))).isCloseTo(-172.8f, within(0.1f));
        assertThat(BirdsTrail.yaw(VELOCITY)).isCloseTo(-103.5f, within(0.1f));
        assertThat(BirdsTrail.climb(new Vec(1, -1, 0))).isCloseTo(-45, within(1.0E-9));
    }

    @Test
    void landingLeavesTheBirdsForTheStageToClear() {
        RecordingStage stage = new RecordingStage(block -> false);
        IntStream.rangeClosed(0, 4).forEach(age -> BirdsTrail.PASSARINHOS.tick(flight(age), stage, new SplittableRandom(age)));

        BirdsTrail.PASSARINHOS.land(flight(5), stage, new SplittableRandom(5));
        BirdsTrail.PASSARINHOS.tick(flight(20), stage, new SplittableRandom(20));

        assertThat(stage.actors).hasSize(1);
        assertThat(stage.alive()).isEqualTo(1);
    }
}

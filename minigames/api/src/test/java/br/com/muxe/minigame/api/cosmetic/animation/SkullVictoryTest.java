package br.com.muxe.minigame.api.cosmetic.animation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Slot;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

class SkullVictoryTest {

    private static final int FLOOR = 10;
    private final Vec origin = new Vec(0.5, FLOOR, 0.5);

    @Test
    void skeletonsClimbOutOfTheGroundInEightTicks() {
        Vec ground = new Vec(3.5, FLOOR, -2.5);

        assertThat(RisenSkeleton.rising(ground, 0).y()).isEqualTo(FLOOR - RisenSkeleton.BURIED);
        assertThat(RisenSkeleton.rising(ground, 4).y()).isCloseTo(FLOOR - 1.25, offset(1e-9));
        assertThat(RisenSkeleton.rising(ground, RisenSkeleton.RISE_TICKS)).isEqualTo(ground);
        assertThat(RisenSkeleton.rising(ground, 40)).isEqualTo(ground);
    }

    @Test
    void oneSkeletonRisesEveryTickAtFirstAndThenEveryOtherTick() {
        assertThat(SkullVictory.spawns(0)).isFalse();
        assertThat(SkullVictory.spawns(1)).isTrue();
        assertThat(SkullVictory.spawns(SkullVictory.SWARM_TICKS)).isTrue();
        assertThat(SkullVictory.spawns(SkullVictory.SWARM_TICKS + 1)).isFalse();
        assertThat(SkullVictory.spawns(SkullVictory.SWARM_TICKS + 2)).isTrue();
        assertThat(SkullVictory.spawns(SkullVictory.LAST_SPAWN + 1)).isFalse();
    }

    @Test
    void nightFallsWhileArmedSkeletonsRiseAndSomeOfThemBlowUp() {
        RecordingStage stage = new RecordingStage(block -> block[1] < FLOOR);
        Timeline timeline = new Timeline();
        new SkullVictory().script(Scene.at(origin, new Vec(0, 0, 1)), stage, timeline, new Random(11));

        for (int tick = 0; tick <= timeline.length(); tick++) {
            timeline.run(tick);
        }

        assertThat(timeline.length()).isEqualTo(SkullVictory.LENGTH);
        assertThat(stage.times).contains(Nightfall.NIGHT);
        List<RecordingStage.FakeActor> skeletons = stage.actors.stream().filter(actor -> actor.type.equals("Skeleton")).toList();
        assertThat(skeletons).hasSizeGreaterThan(45).allSatisfy(skeleton -> assertThat(skeleton.equipment).containsEntry(Slot.HAND, Material.STONE_SWORD));
        assertThat(stage.actors).filteredOn(actor -> actor.type.equals("Firework")).hasSize(SkullVictory.FLARES.length);
        assertThat(stage.particles.get("EXPLOSION_HUGE")).isPositive();
        assertThat(stage.sounds).contains("creeper.primed", "mob.skeleton.death", "dig.gravel");
        assertThat(stage.actors).filteredOn(actor -> actor.type.startsWith("Item:")).isNotEmpty();
        assertThat(stage.alive()).isZero();
    }

    @Test
    void skeletonsRiseAroundTheWinnerAndKeepFacingThemAsTheyWalk() {
        UUID winner = UUID.randomUUID();
        RecordingStage stage = new RecordingStage(block -> block[1] < FLOOR);
        stage.eyesOf.put(winner, origin.add(0, Riders.EYE_HEIGHT, 0));
        Timeline timeline = new Timeline();
        new SkullVictory().script(new Scene(origin, new Vec(0, 0, 1), Optional.empty(), List.of(winner)), stage, timeline, new Random(11));
        for (int tick = 0; tick <= 20; tick++) {
            timeline.run(tick);
        }
        int before = stage.actors.size();
        Vec walkedTo = new Vec(24.5, FLOOR, -6.5);
        stage.eyesOf.put(winner, walkedTo.add(0, Riders.EYE_HEIGHT, 0));

        for (int tick = 21; tick <= 41; tick++) {
            timeline.run(tick);
        }

        List<RecordingStage.FakeActor> later = stage.actors.subList(before, stage.actors.size()).stream().filter(actor -> actor.type.equals("Skeleton")).toList();
        assertThat(later).isNotEmpty().allSatisfy(skeleton -> assertThat(flat(skeleton.position, walkedTo)).isLessThanOrEqualTo(SkullVictory.FARTHEST + 1));
        assertThat(stage.actors.subList(before, stage.actors.size())).filteredOn(actor -> actor.type.equals("Firework")).singleElement()
            .satisfies(flare -> assertThat(flat(flare.position, walkedTo)).isLessThanOrEqualTo(SkullVictory.FLARE_FARTHEST + 1));
        assertThat(stage.actors).filteredOn(actor -> actor.type.equals("Skeleton") && !actor.removed())
            .isNotEmpty().allSatisfy(skeleton -> assertThat(skeleton.yaw).isCloseTo(skeleton.position.yawTowards(walkedTo), offset(1e-3f)));
    }

    private static double flat(Vec a, Vec b) {
        return Math.hypot(a.x() - b.x(), a.z() - b.z());
    }
}

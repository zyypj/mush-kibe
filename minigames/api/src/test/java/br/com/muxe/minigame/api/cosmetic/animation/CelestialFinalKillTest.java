package br.com.muxe.minigame.api.cosmetic.animation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Slot;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.Random;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

class CelestialFinalKillTest {

    private static final Vec VICTIM = new Vec(10.5, 19, 17.5);

    private static Timeline start(RecordingStage stage) {
        Timeline timeline = new Timeline();
        new CelestialFinalKill().script(Scene.at(VICTIM, new Vec(0, 0, -1)), stage, timeline, new Random(5));
        return timeline;
    }

    private static Timeline play(RecordingStage stage, int until) {
        Timeline timeline = start(stage);
        for (int tick = 0; tick <= until; tick++) {
            timeline.run(tick);
        }
        return timeline;
    }

    private static RecordingStage.FakeActor sword(RecordingStage stage) {
        return stage.actors.stream().filter(actor -> actor.type.equals("ArmorStand")).findFirst().orElseThrow();
    }

    @Test
    void itIsTheCelestialEffectAndLastsFortySevenTicks() {
        Timeline timeline = play(new RecordingStage(block -> false), -1);

        assertThat(new CelestialFinalKill().id()).isEqualTo("celestial");
        assertThat(timeline.length()).isEqualTo(47);
    }

    @Test
    void aGoldenSwordAppearsHighAboveTheVictimWithAChime() {
        RecordingStage stage = new RecordingStage(block -> false);

        play(stage, 0);

        RecordingStage.FakeActor sword = sword(stage);
        assertThat(sword.equipment).containsEntry(Slot.HAND, Material.GOLD_SWORD);
        assertThat(sword.pose).isEqualTo(FallingSword.GRIP);
        assertThat(sword.style).isEqualTo(FallingSword.STYLE);
        assertThat(sword.position.y()).isCloseTo(VICTIM.y() + 4 * (1 - 1.0 / 64) - FallingSword.BURIED, offset(1e-9));
        assertThat(stage.sounds).containsExactly("fireworks.launch", "note.pling", "random.orb");
        assertThat(stage.particles).containsEntry("REDSTONE", 3).containsEntry("FIREWORKS_SPARK", 1);
    }

    @Test
    void theSwordFallsFasterEachTickAndSticksIntoTheGroundWhereTheVictimStood() {
        RecordingStage stage = new RecordingStage(block -> false);
        Timeline timeline = start(stage);
        double[] heights = new double[FallingSword.FRAMES];

        for (int tick = 0; tick < FallingSword.FRAMES; tick++) {
            timeline.run(tick);
            heights[tick] = sword(stage).position.y();
        }

        for (int tick = 2; tick < FallingSword.FRAMES; tick++) {
            assertThat(heights[tick - 1] - heights[tick]).isGreaterThan(heights[tick - 2] - heights[tick - 1]);
        }
        Vec landed = sword(stage).position;
        assertThat(landed.y()).isCloseTo(VICTIM.y() - FallingSword.BURIED, offset(1e-9));
        assertThat(landed.x()).isCloseTo(VICTIM.x() + FallingSword.HAND, offset(1e-9));
        assertThat(landed.z()).isCloseTo(VICTIM.z(), offset(1e-9));
        assertThat(sword(stage).yaw).isEqualTo(Vec.ZERO.yawTowards(new Vec(0, 0, -1)));
    }

    @Test
    void theOrbChimeRisesFourTimesWhileTheSwordFalls() {
        RecordingStage stage = new RecordingStage(block -> false);

        play(stage, FallingSword.LANDS_AFTER);

        assertThat(stage.sounds).filteredOn("random.orb"::equals).hasSize(4);
        assertThat(stage.pitches.subList(2, stage.pitches.size())).isSorted();
    }

    @Test
    void theLandingSpreadsARingOfFlamesAndAGoldenFireworkThatPopsAndGoes() {
        RecordingStage stage = new RecordingStage(block -> false);
        Timeline timeline = start(stage);

        for (int tick = 0; tick <= FallingSword.LANDS_AFTER; tick++) {
            timeline.run(tick);
        }

        assertThat(stage.particles).containsEntry("FLAME", FallingSword.FLAMES);
        RecordingStage.FakeActor rocket = stage.actors.stream().filter(actor -> actor.type.equals("Firework")).findFirst().orElseThrow();
        assertThat(rocket.position).isEqualTo(VICTIM.add(0, 1, 0));
        assertThat(rocket.removed()).isFalse();

        timeline.run(FallingSword.LANDS_AFTER + 1);
        timeline.run(FallingSword.LANDS_AFTER + 2);

        assertThat(rocket.removed()).isTrue();
    }

    @Test
    void theStuckSwordTwinklesEveryTenTicksAndLeavesWithABiggerSparkle() {
        RecordingStage stage = new RecordingStage(block -> false);

        Timeline timeline = play(stage, CelestialFinalKill.LENGTH);

        assertThat(stage.sounds).filteredOn("fireworks.twinkle"::equals).hasSize(4);
        assertThat(stage.sounds).last().isEqualTo("fireworks.twinkle_far");
        assertThat(timeline.length()).isEqualTo(CelestialFinalKill.LENGTH);
        assertThat(stage.alive()).isZero();
    }
}

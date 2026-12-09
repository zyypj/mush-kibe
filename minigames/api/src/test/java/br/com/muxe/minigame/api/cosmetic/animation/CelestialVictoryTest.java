package br.com.muxe.minigame.api.cosmetic.animation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;

class CelestialVictoryTest {

    private static final Predicate<int[]> FLAT = block -> block[1] < 37;
    private static final Vec WINNER = new Vec(8.5, 37, -64.5);
    private static final UUID RIDER = UUID.randomUUID();

    private static Timeline start(RecordingStage stage, Scene scene) {
        Timeline timeline = new Timeline();
        new CelestialVictory().script(scene, stage, timeline, new Random(7));
        return timeline;
    }

    private static RecordingStage watched() {
        RecordingStage stage = new RecordingStage(FLAT);
        stage.eyesOf.put(RIDER, WINNER.add(0, 1.62, 0));
        return stage;
    }

    private static Scene followed() {
        return new Scene(WINNER, new Vec(0, 0, 1), Optional.empty(), List.of(RIDER));
    }

    private static List<RecordingStage.FakeActor> swords(RecordingStage stage) {
        return stage.actors.stream().filter(actor -> actor.type.equals("ArmorStand")).toList();
    }

    private static double flatDistance(Vec from, Vec to) {
        return Math.hypot(from.x() - to.x(), from.z() - to.z());
    }

    private static Vec ground(RecordingStage.FakeActor sword) {
        return new Vec(Math.floor(sword.position.x()) + 0.5, sword.position.y() + FallingSword.BURIED, Math.floor(sword.position.z()) + 0.5);
    }

    @Test
    void itIsTheCelestialEffectAndLastsUntilThePlayersAreSentOut() {
        Timeline timeline = start(new RecordingStage(FLAT), Scene.at(WINNER, new Vec(0, 0, 1)));

        assertThat(new CelestialVictory().id()).isEqualTo("celestial");
        assertThat(timeline.length()).isEqualTo(100);
    }

    @Test
    void aLightBeamAndAChimeCallEachSwordATickBeforeItFalls() {
        RecordingStage stage = new RecordingStage(FLAT);
        Timeline timeline = start(stage, Scene.at(WINNER, new Vec(0, 0, 1)));

        timeline.run(CelestialVictory.FIRST_CALL);

        assertThat(stage.particles).containsEntry("FIREWORKS_SPARK", 1);
        assertThat(stage.sounds).containsExactly("fireworks.launch", "note.pling");
        assertThat(swords(stage)).isEmpty();

        timeline.run(CelestialVictory.FIRST_CALL + 1);

        assertThat(swords(stage)).hasSize(1);
    }

    @Test
    void thirtySwordsFallEveryThreeTicksAroundTheWinnerAndStickInTheFloor() {
        RecordingStage stage = new RecordingStage(FLAT);
        Timeline timeline = start(stage, Scene.at(WINNER, new Vec(0, 0, 1)));

        for (int tick = 0; tick < CelestialVictory.LENGTH; tick++) {
            timeline.run(tick);
        }

        assertThat(swords(stage)).hasSize(30);
        assertThat(swords(stage)).allSatisfy(sword -> {
            assertThat(sword.position.y()).isCloseTo(37 - FallingSword.BURIED, offset(1e-9));
            assertThat(flatDistance(ground(sword), WINNER)).isBetween(CelestialVictory.NEAREST - 1, CelestialVictory.FARTHEST + 1);
        });
        assertThat(stage.sounds).filteredOn("random.anvil_land"::equals).hasSize(30);
        assertThat(stage.particles).containsEntry("FLAME", 30 * FallingSword.FLAMES);
    }

    @Test
    void everySwordFacesAwayFromTheWinner() {
        RecordingStage stage = new RecordingStage(FLAT);
        Timeline timeline = start(stage, Scene.at(WINNER, new Vec(0, 0, 1)));

        for (int tick = 0; tick < CelestialVictory.LENGTH; tick++) {
            timeline.run(tick);
        }

        assertThat(swords(stage)).allSatisfy(sword ->
            assertThat(sword.yaw).isEqualTo(Vec.ZERO.yawTowards(CelestialVictory.away(WINNER, ground(sword)))));
    }

    @Test
    void swordsKeepFallingAroundTheWinnerWhereverTheyWalk() {
        RecordingStage stage = watched();
        Timeline timeline = start(stage, followed());
        Vec walked = WINNER.add(60, 0, 40);
        int moved = 46;

        for (int tick = 0; tick < CelestialVictory.LENGTH; tick++) {
            if (tick == moved) {
                stage.eyesOf.put(RIDER, walked.add(0, 1.62, 0));
            }
            timeline.run(tick);
        }

        List<RecordingStage.FakeActor> swords = swords(stage);
        List<RecordingStage.FakeActor> before = swords.subList(0, 15);
        List<RecordingStage.FakeActor> after = swords.subList(15, swords.size());
        assertThat(before).allSatisfy(sword -> assertThat(flatDistance(ground(sword), WINNER)).isLessThan(CelestialVictory.FARTHEST + 1));
        assertThat(after).isNotEmpty().allSatisfy(sword -> {
            assertThat(flatDistance(ground(sword), walked)).isLessThan(CelestialVictory.FARTHEST + 1);
            assertThat(sword.yaw).isEqualTo(Vec.ZERO.yawTowards(CelestialVictory.away(walked, ground(sword))));
        });
    }

    @Test
    void aSwordThatLandedStaysWhereItFellWhenTheWinnerWalksAway() {
        RecordingStage stage = watched();
        Timeline timeline = start(stage, followed());

        for (int tick = 0; tick <= 20; tick++) {
            timeline.run(tick);
        }
        Vec landed = swords(stage).getFirst().position;
        stage.eyesOf.put(RIDER, WINNER.add(30, 1.62, 30));
        for (int tick = 21; tick < CelestialVictory.LENGTH; tick++) {
            timeline.run(tick);
        }

        assertThat(swords(stage).getFirst().position).isEqualTo(landed);
    }

    @Test
    void everythingIsClearedWhenTheRunEnds() {
        RecordingStage stage = watched();
        Timeline timeline = start(stage, followed());

        for (int tick = 0; tick <= timeline.length(); tick++) {
            timeline.run(tick);
        }

        assertThat(stage.alive()).isZero();
    }
}

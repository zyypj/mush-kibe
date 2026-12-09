package br.com.muxe.minigame.api.cosmetic.animation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class RainyVictoryTest {

    private static final Vec ORIGIN = new Vec(-16.5, 38, 59.5);
    private static final UUID WINNER = UUID.randomUUID();

    private static Scene scene() {
        return new Scene(ORIGIN, new Vec(0, 0, -1), Optional.empty(), List.of(WINNER));
    }

    private static Timeline play(RecordingStage stage, int until, long seed) {
        Timeline timeline = new Timeline();
        new RainyVictory().script(scene(), stage, timeline, new Random(seed));
        for (int tick = 0; tick <= until; tick++) {
            timeline.run(tick);
        }
        return timeline;
    }

    @Test
    void itIsTheChuvosoVictoryAndLastsItsNaturalFiveSeconds() {
        Timeline timeline = new Timeline();
        new RainyVictory().script(scene(), new RecordingStage(block -> false), timeline, new Random(1));

        assertThat(new RainyVictory().id()).isEqualTo("chuvoso");
        assertThat(timeline.length()).isEqualTo(100);
    }

    @Test
    void theRainGrowsFromAHintToADownpourOverTheWholeScene() {
        RecordingStage stage = new RecordingStage(block -> false);

        play(stage, 120, 2);

        assertThat(stage.rains).hasSize(100);
        assertThat(stage.rains.getFirst()).isCloseTo(0.01f, within(1.0E-6f));
        assertThat(stage.rains.get(49)).isCloseTo(0.5f, within(1.0E-6f));
        assertThat(stage.rains.getLast()).isCloseTo(1f, within(1.0E-6f));
        assertThat(stage.actors).isEmpty();
    }

    @Test
    void fiveBoltsStrikeTheGroundAroundTheWinnerWithThunder() {
        RecordingStage stage = new RecordingStage(block -> false);
        stage.eyesOf.put(WINNER, ORIGIN.add(0, Riders.EYE_HEIGHT, 0));

        play(stage, 100, 3);

        assertThat(stage.bolts).hasSize(5).allSatisfy(bolt -> {
            assertThat(Math.hypot(bolt.x() - ORIGIN.x(), bolt.z() - ORIGIN.z())).isBetween(9.0, 15.0);
            assertThat(bolt.y()).isCloseTo(ORIGIN.y(), within(1.0E-9));
        });
        assertThat(Collections.frequency(stage.sounds, "ambient.weather.thunder")).isEqualTo(10);
        assertThat(Collections.frequency(stage.sounds, "random.explode")).isEqualTo(5);
        assertThat(stage.sounds).doesNotContain("lightning");
    }

    @Test
    void eachBoltFollowsTheWinnerToWhereTheyStandWhenItStrikes() {
        RecordingStage stage = new RecordingStage(block -> false);
        Vec first = new Vec(0.5, 30, 0.5);
        Vec moved = new Vec(40.5, 34, -20.5);
        stage.eyesOf.put(WINNER, first.add(0, Riders.EYE_HEIGHT, 0));
        Timeline timeline = new Timeline();
        new RainyVictory().script(scene(), stage, timeline, new Random(4));

        for (int tick = 0; tick <= 14; tick++) {
            timeline.run(tick);
        }
        stage.eyesOf.put(WINNER, moved.add(0, Riders.EYE_HEIGHT, 0));
        for (int tick = 15; tick <= 100; tick++) {
            timeline.run(tick);
        }

        assertThat(stage.bolts.subList(0, 3)).allSatisfy(bolt -> assertNear(bolt, first));
        assertThat(stage.bolts.subList(3, 5)).allSatisfy(bolt -> assertNear(bolt, moved));
    }

    @Test
    void withoutAWinnerOnlineTheBoltsStrikeAroundTheSceneOrigin() {
        RecordingStage stage = new RecordingStage(block -> false);
        Timeline timeline = new Timeline();
        new RainyVictory().script(Scene.at(ORIGIN, new Vec(0, 0, -1)), stage, timeline, new Random(5));

        for (int tick = 0; tick <= 100; tick++) {
            timeline.run(tick);
        }

        assertThat(stage.bolts).hasSize(5).allSatisfy(bolt -> assertNear(bolt, ORIGIN));
    }

    private static void assertNear(Vec bolt, Vec winner) {
        assertThat(Math.hypot(bolt.x() - winner.x(), bolt.z() - winner.z())).isBetween(9.0, 15.0);
        assertThat(bolt.y()).isCloseTo(winner.y(), within(1.0E-9));
    }
}

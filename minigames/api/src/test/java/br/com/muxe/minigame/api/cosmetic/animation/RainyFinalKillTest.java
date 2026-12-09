package br.com.muxe.minigame.api.cosmetic.animation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class RainyFinalKillTest {

    private static final Vec VICTIM = new Vec(10.5, 19, 17.5);

    private static Timeline play(Stage stage, int until, long seed) {
        Timeline timeline = new Timeline();
        new RainyFinalKill().script(Scene.at(VICTIM, new Vec(0, 0, 1)), stage, timeline, new Random(seed));
        for (int tick = 0; tick <= until; tick++) {
            timeline.run(tick);
        }
        return timeline;
    }

    @Test
    void itIsTheChuvosoFinalKillAndRainsForThreeSeconds() {
        Timeline timeline = new Timeline();
        new RainyFinalKill().script(Scene.at(VICTIM, new Vec(0, 0, 1)), new RecordingStage(block -> false), timeline, new Random(1));

        assertThat(new RainyFinalKill().id()).isEqualTo("chuvoso");
        assertThat(timeline.length()).isEqualTo(60);
    }

    @Test
    void theKillOpensWithThunderASplashAndACloudBurstOverTheVictim() {
        RecordingStage stage = new RecordingStage(block -> false);

        play(stage, 0, 3);

        assertThat(stage.sounds).containsExactly("ambient.weather.thunder", "random.splash", "random.orb", "ambient.weather.rain");
        assertThat(stage.pitches.get(0)).isCloseTo(1.595f, within(0.01f));
        assertThat(stage.pitches.get(2)).isCloseTo(1.802f, within(0.01f));
        assertThat(stage.particles).containsEntry("CLOUD", 2).containsEntry("DRIP_WATER", 3).containsEntry("WATER_SPLASH", 1);
        assertThat(stage.actors).isEmpty();
    }

    @Test
    void theCloudKeepsRainingThreeDropsATickForSixtyTicks() {
        RecordingStage stage = new RecordingStage(block -> false);

        play(stage, 80, 5);

        assertThat(stage.particles).containsEntry("CLOUD", 61).containsEntry("DRIP_WATER", 180).containsEntry("WATER_SPLASH", 20);
        assertThat(Collections.frequency(stage.sounds, "ambient.weather.rain")).isEqualTo(4);
    }

    @Test
    void theDropBouncesBackAndSplashesASecondTime() {
        RecordingStage stage = new RecordingStage(block -> false);

        play(stage, 80, 7);

        assertThat(stage.sounds).containsExactly(
            "ambient.weather.thunder",
            "random.splash",
            "random.orb",
            "ambient.weather.rain",
            "random.orb",
            "random.orb",
            "mob.chicken.plop",
            "ambient.weather.rain",
            "random.splash",
            "random.orb",
            "ambient.weather.rain",
            "ambient.weather.rain");
        assertThat(stage.particles.get("FIREWORKS_SPARK")).isGreaterThan(1);
        assertThat(stage.actors).isEmpty();
    }

    @Test
    void ripplesSpreadFastAndSlowDownAtTheirFullSize() {
        assertThat(Splash.rippleRadius(2.4, 1)).isCloseTo(0.196, within(0.01));
        assertThat(Splash.rippleRadius(2.4, 12)).isCloseTo(1.8, within(0.01));
        assertThat(Splash.rippleRadius(2.4, 24)).isCloseTo(2.4, within(1.0E-9));
        assertThat(Splash.points(0.196)).isEqualTo(6);
        assertThat(Splash.points(0.733)).isEqualTo(15);
    }

    @Test
    void theJetHeadPeaksAboveTwoBlocksAndFallsBackAtTheSecondSplash() {
        assertThat(Splash.head(0)).isCloseTo(1.72, within(1.0E-9));
        assertThat(Splash.head(3)).isCloseTo(2.02, within(1.0E-9));
        assertThat(Splash.head(12)).isCloseTo(-0.32, within(1.0E-9));
        assertThat(RainyFinalKill.JET + Splash.jetLength() - 1).isEqualTo(RainyFinalKill.IMPACT);
    }

    @Test
    void everyWaterDotIsOneOfTheBluesNearTheVictim() {
        List<Vec[]> dots = new ArrayList<>();
        Stage stage = (Stage) Proxy.newProxyInstance(Stage.class.getClassLoader(), new Class<?>[] {Stage.class}, (proxy, method, args) -> {
            if (method.getName().equals("particle") && args[0].equals("REDSTONE")) {
                dots.add(new Vec[] {(Vec) args[1], (Vec) args[3]});
            }
            return null;
        });

        play(stage, 80, 9);

        assertThat(dots).isNotEmpty().allSatisfy(dot -> {
            assertThat(Splash.WATER).contains(dot[1]);
            assertThat(Math.hypot(dot[0].x() - VICTIM.x(), dot[0].z() - VICTIM.z())).isLessThanOrEqualTo(2.4 + 1.0E-9);
            assertThat(dot[0].y() - VICTIM.y()).isBetween(-1.0, 2.1);
        });
        assertThat(dots).anySatisfy(dot -> assertThat(dot[0].y() - VICTIM.y()).isGreaterThan(2.0));
    }
}

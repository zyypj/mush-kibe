package br.com.muxe.minigame.api.cosmetic.animation;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.SceneAnimation;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.random.RandomGenerator;

public final class RainyVictory implements SceneAnimation {

    static final int LENGTH = 100;
    static final float RAIN_STEP = 0.01f;
    static final int[] BOLTS = {1, 8, 14, 49, 79};
    static final double MIN_REACH = 9;
    static final double MAX_REACH = 15;
    static final float NEAR_VOLUME = 1;
    static final double MIN_NEAR_PITCH = 0.87;
    static final double MAX_NEAR_PITCH = 1.13;
    static final float FAR_VOLUME = 10000;
    static final double MIN_FAR_PITCH = 0.8;
    static final double MAX_FAR_PITCH = 1;
    static final float BLAST_VOLUME = 2;
    static final double MIN_BLAST_PITCH = 0.5;
    static final double MAX_BLAST_PITCH = 0.7;

    @Override
    public String id() {
        return "chuvoso";
    }

    @Override
    public void script(Scene scene, Stage stage, Timeline timeline, RandomGenerator random) {
        timeline.repeat(0, LENGTH - 1, 1, tick -> stage.rain(strength(tick)));
        for (int bolt : BOLTS) {
            timeline.at(bolt, () -> strike(stage, feet(scene, stage), random));
        }
        timeline.lasts(LENGTH);
    }

    static float strength(int tick) {
        return Math.min(1, (tick + 1) * RAIN_STEP);
    }

    private static void strike(Stage stage, Vec winner, RandomGenerator random) {
        Vec spot = winner.add(Kit.horizontal(random.nextDouble() * 360, Kit.between(random, MIN_REACH, MAX_REACH)));
        stage.silentLightning(spot);
        stage.sound("ambient.weather.thunder", winner, NEAR_VOLUME, (float) Kit.between(random, MIN_NEAR_PITCH, MAX_NEAR_PITCH));
        stage.sound("ambient.weather.thunder", spot, FAR_VOLUME, (float) Kit.between(random, MIN_FAR_PITCH, MAX_FAR_PITCH));
        stage.sound("random.explode", spot, BLAST_VOLUME, (float) Kit.between(random, MIN_BLAST_PITCH, MAX_BLAST_PITCH));
    }

    private static Vec feet(Scene scene, Stage stage) {
        return scene.riders().stream().findFirst().flatMap(stage::eyes).map(eyes -> eyes.add(0, -Riders.EYE_HEIGHT, 0)).orElse(scene.origin());
    }
}

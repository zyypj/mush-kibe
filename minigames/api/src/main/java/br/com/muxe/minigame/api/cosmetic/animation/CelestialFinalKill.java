package br.com.muxe.minigame.api.cosmetic.animation;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.SceneAnimation;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.random.RandomGenerator;

public final class CelestialFinalKill implements SceneAnimation {

    static final int LENGTH = 47;
    static final double DROP = 4;
    static final int FIRST_SPARKLE = 9;
    static final int SPARKLE_EVERY = 10;
    static final int LAST_SPARKLE = 39;
    static final double FIRST_SPARKLE_HEIGHT = 1;
    static final int FAREWELL_SPARKS = 20;
    static final Vec FAREWELL_SPREAD = new Vec(0.2, 0.6, 0.2);

    @Override
    public String id() {
        return "celestial";
    }

    @Override
    public void script(Scene scene, Stage stage, Timeline timeline, RandomGenerator random) {
        Vec origin = scene.origin();
        FallingSword sword = new FallingSword(stage, random, origin, scene.facing(), DROP);
        timeline.at(0, () -> {
            stage.sound("fireworks.launch", origin, 1, SoundPitch.of(88));
            stage.sound("note.pling", origin, 0.8f, SoundPitch.of(126));
        });
        int landing = sword.fall(timeline, 0);
        timeline.repeat(landing + 1, LENGTH - 1, 1, tick -> sword.glitter());
        timeline.at(FIRST_SPARKLE, () -> twinkle(stage, sword, FIRST_SPARKLE_HEIGHT));
        timeline.repeat(FIRST_SPARKLE + SPARKLE_EVERY, LAST_SPARKLE, SPARKLE_EVERY, index -> twinkle(stage, sword, FallingSword.SPARKLE_HEIGHT));
        timeline.at(LENGTH, () -> {
            stage.particle("FIREWORKS_SPARK", origin.add(0, FallingSword.SPARKLE_HEIGHT, 0), FAREWELL_SPARKS, FAREWELL_SPREAD, 0);
            stage.sound("fireworks.twinkle_far", origin, 1, SoundPitch.of(75));
            sword.remove();
        });
        timeline.lasts(LENGTH);
    }

    private static void twinkle(Stage stage, FallingSword sword, double above) {
        sword.sparkle(above);
        stage.sound("fireworks.twinkle", sword.ground(), 0.3f, SoundPitch.of(113));
    }
}

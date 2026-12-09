package br.com.muxe.minigame.api.cosmetic.animation;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.SceneAnimation;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

public final class CelestialVictory implements SceneAnimation {

    static final int LENGTH = 100;
    static final int FIRST_CALL = 1;
    static final int CALL_EVERY = 3;
    static final int LAST_CALL = LENGTH - FallingSword.FRAMES - 2;
    static final double DROP = 8;
    static final double NEAREST = 3;
    static final double FARTHEST = 12;
    static final double BEAM_HEIGHT = 9.5;
    static final int BEAM_SPARKS = 10;
    static final Vec BEAM_SPREAD = new Vec(0.1, 1.5, 0.1);
    static final int FIRST_SPARKLE = 2;
    static final int SPARKLE_EVERY = 10;
    static final double FIRST_SPARKLE_HEIGHT = 2;
    static final double EYES = 1.62;

    @Override
    public String id() {
        return "celestial";
    }

    @Override
    public void script(Scene scene, Stage stage, Timeline timeline, RandomGenerator random) {
        List<FallingSword> swords = new ArrayList<>();
        for (int call = FIRST_CALL; call <= LAST_CALL; call += CALL_EVERY) {
            int beam = call;
            timeline.at(beam, () -> swords.add(call(stage, timeline, random, winner(scene, stage), beam)));
        }
        timeline.at(LENGTH, () -> swords.forEach(FallingSword::remove));
        timeline.lasts(LENGTH);
    }

    static Vec winner(Scene scene, Stage stage) {
        if (scene.riders().isEmpty()) {
            return scene.origin();
        }
        return stage.eyes(scene.riders().getFirst()).map(eyes -> eyes.add(0, -EYES, 0)).orElse(scene.origin());
    }

    private static FallingSword call(Stage stage, Timeline timeline, RandomGenerator random, Vec winner, int beam) {
        Vec ground = spot(stage, winner, random);
        FallingSword sword = new FallingSword(stage, random, ground, away(winner, ground), DROP);
        stage.particle("FIREWORKS_SPARK", ground.add(0, BEAM_HEIGHT, 0), BEAM_SPARKS, BEAM_SPREAD, 0);
        stage.sound("fireworks.launch", ground, 1, SoundPitch.of(88));
        stage.sound("note.pling", ground, 0.8f, SoundPitch.of(126));
        int landing = sword.fall(timeline, beam + 1);
        timeline.at(landing, () -> {
            stage.sound("random.anvil_land", ground, 0.6f, SoundPitch.of(126));
            stage.sound("mob.zombie.metal", ground, 1, SoundPitch.of(37));
            stage.sound("random.levelup", ground, 0.8f, SoundPitch.of(100));
            stage.sound("fireworks.twinkle", ground, 1, SoundPitch.of(63));
        });
        timeline.repeat(landing + 1, LENGTH - 1, 1, tick -> sword.glitter());
        timeline.at(landing + FIRST_SPARKLE, () -> sword.sparkle(FIRST_SPARKLE_HEIGHT));
        int next = landing + FIRST_SPARKLE + SPARKLE_EVERY;
        if (next < LENGTH) {
            timeline.repeat(next, LENGTH - 1, SPARKLE_EVERY, index -> sword.sparkle(FallingSword.SPARKLE_HEIGHT));
        }
        return sword;
    }

    static Vec spot(Stage stage, Vec winner, RandomGenerator random) {
        Vec offset = Kit.horizontal(random.nextDouble() * 360, Kit.between(random, NEAREST, FARTHEST));
        int x = (int) Math.floor(winner.x() + offset.x());
        int z = (int) Math.floor(winner.z() + offset.z());
        int top = stage.highest(x, z);
        double ground = top < 0 ? Math.floor(winner.y()) : top + 1;
        return new Vec(x + 0.5, ground, z + 0.5);
    }

    static Vec away(Vec winner, Vec ground) {
        Vec flat = new Vec(ground.x() - winner.x(), 0, ground.z() - winner.z());
        return flat.length() == 0 ? new Vec(0, 0, 1) : flat.normalize();
    }
}

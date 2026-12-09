package br.com.muxe.minigame.api.cosmetic.animation;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.SceneAnimation;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import br.com.muxe.minigame.api.cosmetic.animation.Splash.Crown;
import java.util.random.RandomGenerator;

public final class RainyFinalKill implements SceneAnimation {

    static final int LENGTH = 60;
    static final double CLOUD_HEIGHT = 3.5;
    static final double DRIP_HEIGHT = 3.2;
    static final double DRIP_RADIUS = 1.2;
    static final int DRIPS = 3;
    static final int BURST = 30;
    static final int PUFFS = 4;
    static final Vec BURST_SPREAD = new Vec(0.9, 0.2, 0.9);
    static final Vec CLOUD_SPREAD = new Vec(0.9, 0.15, 0.9);
    static final int SPLASHES = 3;
    static final int SPLASH_EVERY = 3;
    static final Vec SPLASH_SPREAD = new Vec(0.9, 0, 0.9);
    static final int RAIN_SOUND_EVERY = 15;
    static final int JET = 3;
    static final int IMPACT = 22;
    static final double IMPACT_HEIGHT = 0.3;
    static final int IMPACT_SPARKS = 4;
    static final Vec IMPACT_SPREAD = new Vec(0.2, 0.1, 0.2);
    static final Crown FIRST_CROWN = new Crown(12, 0.42, 0.07, 0.38, 0.235, 0.025, 12);
    static final Crown SECOND_CROWN = new Crown(6, 0.21, 0.035, 0.3, 0.13, 0.02, 9);
    static final int[] RIPPLE_STARTS = {0, 4, 8, IMPACT + 1};
    static final double[] RIPPLE_RADII = {2.4, 1.92, 1.44, 1.2};

    @Override
    public String id() {
        return "chuvoso";
    }

    @Override
    public void script(Scene scene, Stage stage, Timeline timeline, RandomGenerator random) {
        Vec origin = scene.origin();
        Vec cloud = origin.add(0, CLOUD_HEIGHT, 0);
        timeline.at(0, () -> {
            stage.particle("CLOUD", cloud, BURST, BURST_SPREAD, 0);
            stage.sound("ambient.weather.thunder", cloud, 0.5f, SoundPitch.of(100));
            stage.sound("random.splash", origin, 1, SoundPitch.of(100));
            stage.sound("random.orb", origin, 0.6f, SoundPitch.of(113));
        });
        timeline.repeat(0, LENGTH - 1, 1, tick -> rain(stage, origin, random));
        timeline.repeat(0, LENGTH - 1, SPLASH_EVERY, tick -> stage.particle("WATER_SPLASH", origin.add(0, Splash.FLOOR, 0), SPLASHES, SPLASH_SPREAD, 1));
        timeline.repeat(0, LENGTH - 1, RAIN_SOUND_EVERY, tick -> stage.sound("ambient.weather.rain", origin, 0.5f, SoundPitch.of(75)));
        timeline.at(3, () -> stage.sound("random.orb", origin, 0.4f, SoundPitch.of(113)));
        timeline.at(7, () -> stage.sound("random.orb", origin, 0.4f, SoundPitch.of(126)));
        timeline.at(10, () -> stage.sound("mob.chicken.plop", origin, 0.6f, SoundPitch.of(126)));
        timeline.at(IMPACT, () -> {
            stage.sound("random.splash", origin, 0.5f, SoundPitch.of(126));
            stage.sound("random.orb", origin, 0.6f, SoundPitch.of(126));
            stage.particle("FIREWORKS_SPARK", origin.add(0, IMPACT_HEIGHT, 0), IMPACT_SPARKS, IMPACT_SPREAD, 0);
        });
        Splash splash = new Splash(stage, origin, random);
        for (int ripple = 0; ripple < RIPPLE_STARTS.length; ripple++) {
            splash.ripple(timeline, RIPPLE_STARTS[ripple], RIPPLE_RADII[ripple]);
        }
        splash.crown(timeline, 0, FIRST_CROWN);
        splash.jet(timeline, JET);
        splash.crown(timeline, IMPACT + 1, SECOND_CROWN);
        timeline.lasts(LENGTH);
    }

    private static void rain(Stage stage, Vec origin, RandomGenerator random) {
        stage.particle("CLOUD", origin.add(0, CLOUD_HEIGHT, 0), PUFFS, CLOUD_SPREAD, 0);
        for (int drip = 0; drip < DRIPS; drip++) {
            Vec offset = Kit.horizontal(random.nextDouble() * 360, Math.sqrt(random.nextDouble()) * DRIP_RADIUS);
            stage.particle("DRIP_WATER", origin.add(offset).add(0, DRIP_HEIGHT, 0), 0, Vec.ZERO, 1);
        }
    }
}

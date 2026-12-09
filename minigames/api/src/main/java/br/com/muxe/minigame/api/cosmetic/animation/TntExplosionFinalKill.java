package br.com.muxe.minigame.api.cosmetic.animation;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.SceneAnimation;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.random.RandomGenerator;

public final class TntExplosionFinalKill implements SceneAnimation {

    static final int[] BLASTS = {19, 25, 29};

    @Override
    public String id() {
        return "explosao-de-tnt";
    }

    @Override
    public void script(Scene scene, Stage stage, Timeline timeline, RandomGenerator random) {
        TntVolley.script(scene, stage, timeline, random, BLASTS);
    }

    static Vec launch(double degrees) {
        return TntVolley.launch(degrees);
    }
}

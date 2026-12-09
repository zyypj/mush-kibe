package br.com.muxe.minigame.api.cosmetic.animation;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.SceneAnimation;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import java.util.random.RandomGenerator;

public final class ExplosionFinalKill implements SceneAnimation {

    static final int[] BLASTS = {19, 24, 30};

    @Override
    public String id() {
        return "explosao";
    }

    @Override
    public void script(Scene scene, Stage stage, Timeline timeline, RandomGenerator random) {
        TntVolley.script(scene, stage, timeline, random, BLASTS);
    }
}

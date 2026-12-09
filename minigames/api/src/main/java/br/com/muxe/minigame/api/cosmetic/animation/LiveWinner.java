package br.com.muxe.minigame.api.cosmetic.animation;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;

final class LiveWinner {

    private LiveWinner() {
    }

    static Vec feet(Scene scene, Stage stage) {
        if (scene.riders().isEmpty()) {
            return scene.origin();
        }
        return stage.eyes(scene.riders().getFirst()).map(eyes -> eyes.add(0, -Riders.EYE_HEIGHT, 0)).orElse(scene.origin());
    }
}

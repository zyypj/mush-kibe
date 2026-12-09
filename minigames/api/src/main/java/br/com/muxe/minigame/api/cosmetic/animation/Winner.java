package br.com.muxe.minigame.api.cosmetic.animation;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.Optional;
import java.util.UUID;

final class Winner {

    private Winner() {
    }

    static Optional<UUID> of(Scene scene) {
        return scene.riders().stream().findFirst();
    }

    static Vec feet(Scene scene, Stage stage) {
        return feet(of(scene), scene, stage);
    }

    static Vec feet(Optional<UUID> player, Scene scene, Stage stage) {
        return player.flatMap(stage::eyes).map(eyes -> eyes.add(0, -Riders.EYE_HEIGHT, 0)).orElse(scene.origin());
    }

    static Vec facing(Scene scene, Stage stage) {
        return of(scene).flatMap(stage::look).map(look -> new Vec(look.x(), 0, look.z()))
            .filter(look -> look.length() > Riders.FLAT_LOOK).map(Vec::normalize).orElse(scene.facing());
    }
}

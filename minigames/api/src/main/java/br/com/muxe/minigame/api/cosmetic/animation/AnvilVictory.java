package br.com.muxe.minigame.api.cosmetic.animation;

import br.com.muxe.core.bukkit.cosmetic.animation.Ground;
import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.SceneAnimation;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.random.RandomGenerator;

public final class AnvilVictory implements SceneAnimation {

    static final int LENGTH = 100;
    static final int FIRST_DROP = 2;
    static final int DROP_EVERY = 3;
    static final int LAST_DROP = LENGTH - FallingAnvil.FALL_TICKS - FallingAnvil.CLEAR_DELAY;
    static final double MIN_AWAY = 3;
    static final int SEARCH_ABOVE = 16;

    @Override
    public String id() {
        return "bigorna";
    }

    @Override
    public void script(Scene scene, Stage stage, Timeline timeline, RandomGenerator random) {
        Vec origin = scene.origin();
        Quarry quarry = new Quarry(stage, random);
        List<FallingAnvil> anvils = new ArrayList<>();
        int copies = scene.area().copies();
        timeline.at(0, () -> stage.sound("random.anvil_land", origin, 1, 37 / 63f));
        timeline.repeat(FIRST_DROP, LAST_DROP, DROP_EVERY, offset -> {
            Vec winner = LiveWinner.feet(scene, stage);
            for (int copy = 0; copy < copies; copy++) {
                Vec spot = Kit.drop(scene.area(), winner, MIN_AWAY, random);
                landing(quarry, spot, winner.y()).ifPresent(floor -> anvils.add(new FallingAnvil(stage, quarry, random, column(spot, floor))));
            }
        });
        timeline.repeat(0, LENGTH - 1, 1, tick -> {
            anvils.removeIf(FallingAnvil::step);
            quarry.update();
        });
        timeline.at(LENGTH, () -> {
            anvils.forEach(FallingAnvil::remove);
            anvils.clear();
            quarry.clear();
        });
        timeline.lasts(LENGTH);
    }

    static OptionalDouble landing(Quarry quarry, Vec spot, double winnerY) {
        return Ground.hit(quarry::solid, spot.x(), winnerY + SEARCH_ABOVE, spot.z(), SEARCH_ABOVE + Ground.DEPTH);
    }

    static Vec column(Vec spot, double floor) {
        return new Vec(Math.floor(spot.x()) + 0.5, floor, Math.floor(spot.z()) + 0.5);
    }
}

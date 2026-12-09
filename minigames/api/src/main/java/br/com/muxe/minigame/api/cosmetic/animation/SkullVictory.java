package br.com.muxe.minigame.api.cosmetic.animation;

import br.com.muxe.core.bukkit.cosmetic.animation.Ground;
import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.SceneAnimation;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Actor;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public final class SkullVictory implements SceneAnimation {

    static final int LENGTH = 100;
    static final int SWARM_TICKS = 10;
    static final int SPAWN_EVERY = 2;
    static final int LAST_SPAWN = LENGTH - RisenSkeleton.RISE_TICKS;
    static final double NEAREST = 2;
    static final double FARTHEST = 11;
    static final int[] FLARES = {0, 30, 60, 90};
    static final double FLARE_NEAREST = 5;
    static final double FLARE_FARTHEST = 12;
    static final double FLARE_LOWEST = 7;
    static final double FLARE_HIGHEST = 10.5;
    static final int BLACK = 0x000000;
    static final int DROP_LIFE = 34;
    static final int BURST = 17;

    @Override
    public String id() {
        return "caveira";
    }

    @Override
    public void script(Scene scene, Stage stage, Timeline timeline, RandomGenerator random) {
        List<RisenSkeleton> skeletons = new ArrayList<>();
        List<Drop> drops = new ArrayList<>();
        Nightfall.schedule(stage, timeline);
        for (int flare : FLARES) {
            timeline.at(flare, () -> flare(scene, stage, timeline, random, flare));
        }
        timeline.repeat(0, LENGTH - 1, 1, tick -> {
            Vec winner = LiveWinner.feet(scene, stage);
            drops.removeIf(drop -> {
                if (drop.expires() > tick) {
                    return false;
                }
                drop.item().remove();
                return true;
            });
            for (RisenSkeleton skeleton : skeletons) {
                skeleton.step(winner).forEach(item -> drops.add(new Drop(item, tick + DROP_LIFE)));
            }
            skeletons.removeIf(RisenSkeleton::gone);
            if (spawns(tick)) {
                spot(stage, winner, random).ifPresent(ground -> skeletons.add(new RisenSkeleton(stage, random, ground, winner)));
            }
        });
        timeline.at(LENGTH, () -> {
            skeletons.forEach(RisenSkeleton::remove);
            drops.forEach(drop -> drop.item().remove());
        });
        timeline.lasts(LENGTH);
    }

    static boolean spawns(int tick) {
        if (tick < 1 || tick > LAST_SPAWN) {
            return false;
        }
        return tick <= SWARM_TICKS || (tick - SWARM_TICKS) % SPAWN_EVERY == 0;
    }

    static Optional<Vec> spot(Stage stage, Vec winner, RandomGenerator random) {
        Vec away = Kit.horizontal(random.nextDouble() * 360, Kit.between(random, NEAREST, FARTHEST));
        double x = Math.floor(winner.x() + away.x()) + 0.5;
        double z = Math.floor(winner.z() + away.z()) + 0.5;
        double probe = winner.y() + 0.5;
        double floor = Ground.surface(stage::solid, x, probe, z);
        return floor == probe ? Optional.empty() : Optional.of(new Vec(x, floor, z));
    }

    private static void flare(Scene scene, Stage stage, Timeline timeline, RandomGenerator random, int tick) {
        Vec winner = LiveWinner.feet(scene, stage);
        Vec away = Kit.horizontal(random.nextDouble() * 360, Kit.between(random, FLARE_NEAREST, FLARE_FARTHEST));
        Vec spot = winner.add(away.x(), Kit.between(random, FLARE_LOWEST, FLARE_HIGHEST), away.z());
        stage.sound("mob.blaze.death", spot, 0.6f, 31 / 63f);
        stage.sound("ambient.weather.thunder", spot, 0.5f, 1);
        Actor rocket = stage.firework(spot, List.of(Kit.fading(Kit.LARGE_BALL, false, true, BLACK, Kit.WHITE)));
        stage.sound("fireworks.launch", spot, 3, 1);
        timeline.at(tick + 1, () -> rocket.status(BURST));
        timeline.at(tick + 2, rocket::remove);
    }

    private record Drop(Actor item, int expires) {
    }
}

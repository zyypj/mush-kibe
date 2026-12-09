package br.com.muxe.minigame.api.cosmetic.animation;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.SceneAnimation;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Actor;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.StandStyle;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;
import org.bukkit.Material;

public final class AnvilFinalKill implements SceneAnimation {

    static final double DROP_HEIGHT = 10;
    static final double FIRST_FALL = 0.8125;
    static final double FALL_STEP = 0.197;
    static final int IMPACT = 7;
    static final int CLEAR_ANVIL = 37;
    static final int CLEAR_PIECES = 42;
    static final double CLOUD_ABOVE = 1;
    static final double SHADOW_ABOVE = 0.1;
    static final double DUST_ABOVE = 0.3;
    static final double FLAME_ABOVE = 0.5;
    static final double PIECES_ABOVE = 0.28;
    static final int FLAMES = 50;
    static final double FLAME_MIN_REACH = 0.2;
    static final double FLAME_MAX_REACH = 0.47;
    static final double FLAME_MAX_RISE = 0.05;
    static final int PIECES = 12;
    static final double PIECE_MIN_PUSH = 0.19;
    static final double PIECE_MAX_PUSH = 0.29;
    static final double PIECE_MIN_LIFT = 0.19;
    static final double PIECE_MAX_LIFT = 0.28;

    @Override
    public String id() {
        return "bigorna";
    }

    @Override
    public void script(Scene scene, Stage stage, Timeline timeline, RandomGenerator random) {
        Vec origin = scene.origin();
        Actor[] cast = new Actor[3];
        timeline.at(0, () -> {
            stage.particle("CLOUD", origin.add(0, CLOUD_ABOVE, 0), 10, new Vec(0.3, 0.6, 0.3), 0.02);
            stage.sound("mob.skeleton.say", origin, 1, 50 / 63f);
            stage.sound("random.anvil_use", origin, 0.8f, 37 / 63f);
            cast[0] = stage.mob("Skeleton", origin, VictimBody.facingKiller(scene));
            cast[1] = stage.armorStand(origin.add(0, DROP_HEIGHT, 0), 0, StandStyle.HIDDEN);
            cast[2] = stage.fallingBlock(origin.add(0, DROP_HEIGHT, 0), Material.ANVIL, 2);
            cast[2].ride(cast[1]);
        });
        timeline.repeat(0, IMPACT, 1, tick -> {
            cast[1].teleport(origin.add(0, height(tick + 1), 0), 0, 0);
            if (tick < IMPACT) {
                stage.particle("SMOKE_NORMAL", origin.add(0, SHADOW_ABOVE, 0), 3, new Vec(0.3, 0, 0.3), 0);
            }
        });
        List<Actor> pieces = new ArrayList<>();
        timeline.at(IMPACT, () -> {
            cast[0].remove();
            crush(stage, origin, random);
            double first = random.nextDouble() * 360;
            for (int piece = 0; piece < PIECES; piece++) {
                Actor item = piece == 0 ? stage.item(origin.add(0, PIECES_ABOVE, 0), Material.SKULL_ITEM, 0) : stage.item(origin.add(0, PIECES_ABOVE, 0), Material.BONE, 0);
                item.velocity(scatter(first + piece * 360.0 / PIECES, random));
                pieces.add(item);
            }
        });
        timeline.at(CLEAR_ANVIL, () -> {
            stage.particle("CLOUD", origin.add(0, FLAME_ABOVE, 0), 8, new Vec(0.3, 0.3, 0.3), 0.02);
            cast[2].remove();
            cast[1].remove();
        });
        timeline.at(CLEAR_PIECES, () -> pieces.forEach(Actor::remove));
    }

    static double height(int steps) {
        return Math.max(0, DROP_HEIGHT - FIRST_FALL * steps - FALL_STEP * steps * (steps - 1) / 2);
    }

    static Vec scatter(double degrees, RandomGenerator random) {
        return Kit.horizontal(degrees, Kit.between(random, PIECE_MIN_PUSH, PIECE_MAX_PUSH)).add(0, Kit.between(random, PIECE_MIN_LIFT, PIECE_MAX_LIFT), 0);
    }

    @SuppressWarnings("deprecation")
    private static void crush(Stage stage, Vec origin, RandomGenerator random) {
        Vec dust = origin.add(0, DUST_ABOVE, 0);
        stage.particle("BLOCK_DUST", dust, 30, new Vec(0.4, 0.2, 0.4), 0.15, Kit.blockId(Material.ANVIL, 0));
        stage.particle("ITEM_CRACK", dust, 25, new Vec(0.3, 0.3, 0.3), 0.15, Material.BONE.getId(), 0);
        stage.particle("SMOKE_LARGE", dust, 10, new Vec(0.4, 0.2, 0.4), 0.05);
        Vec flames = origin.add(0, FLAME_ABOVE, 0);
        for (int flame = 0; flame < FLAMES; flame++) {
            Vec heading = Kit.horizontal(random.nextDouble() * 360, Kit.between(random, FLAME_MIN_REACH, FLAME_MAX_REACH));
            stage.particle("FLAME", flames, 0, heading.add(0, random.nextDouble() * FLAME_MAX_RISE, 0), 1);
        }
        stage.sound("random.anvil_land", origin, 1.5f, 50 / 63f);
        stage.sound("mob.endermen.scream", origin, 1, 75 / 63f);
        stage.sound("mob.skeleton.death", origin, 1, 50 / 63f);
        stage.sound("mob.zombie.woodbreak", origin, 0.6f, 100 / 63f);
    }
}

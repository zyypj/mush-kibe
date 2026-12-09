package br.com.muxe.minigame.api.cosmetic.animation;

import br.com.muxe.core.bukkit.cosmetic.animation.Scene;
import br.com.muxe.core.bukkit.cosmetic.animation.SceneAnimation;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Actor;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;
import org.bukkit.Material;

public final class GrinningSkullFinalKill implements SceneAnimation {

    static final int LENGTH = 77;
    static final int RISEN = 9;
    static final int GROUND_SMOKE_UNTIL = 11;
    static final int GROAN = 11;
    static final int FIRST_CACKLE = 15;
    static final int CACKLE_EVERY = 4;
    static final int LAST_CACKLE = 31;
    static final int MIN_CACKLE_PITCH = 32;
    static final int MAX_CACKLE_PITCH = 50;
    static final int FIRST_BONE = 14;
    static final int BONE_EVERY = 3;
    static final int BONES = 7;
    static final int BONE_LIFE = 36;
    static final double BONE_HEIGHT = 1.25;
    static final double BONE_REACH = 0.12;
    static final double BONE_LIFT = 0.15;
    static final int LUNGE = 34;
    static final int SHATTER = 45;
    static final double CLOUD_HEIGHT = 1;
    static final double CLOUD_RADIUS = 2.5;
    static final int OPENING_DUST = 80;
    static final int LUNGE_DUST = 60;
    static final int SHATTER_DUST = 100;
    static final double SHATTER_HEIGHT = 1.5;
    static final double SHATTER_RADIUS = 2;
    static final int GROUND_DUST = 6;
    static final double GROUND_RADIUS = 0.8;
    static final double GROUND_RISE = 0.45;
    static final int AURA_DUST = 3;
    static final double AURA_REACH = 0.6;
    static final double AURA_RISE = 0.3;
    static final int PIECES = 16;
    static final int SKULL_EVERY = 4;
    static final double PIECE_MIN_REACH = 0.18;
    static final double PIECE_MAX_REACH = 0.28;
    static final double PIECE_MIN_LIFT = 0.21;
    static final double PIECE_MAX_LIFT = 0.35;

    @Override
    public String id() {
        return "caveira";
    }

    @Override
    public void script(Scene scene, Stage stage, Timeline timeline, RandomGenerator random) {
        Vec origin = scene.origin();
        Vec cloud = origin.add(0, CLOUD_HEIGHT, 0);
        GrinningSkull skull = new GrinningSkull(stage, origin, scene.facing().multiply(-1));
        List<OrbitingSkull> guards = new ArrayList<>();
        timeline.at(0, () -> {
            stage.particle("SMOKE_LARGE", cloud, 25, new Vec(0.6, 0.6, 0.6), 0.02);
            ball(stage, random, cloud, CLOUD_RADIUS, OPENING_DUST, 0);
            stage.sound("mob.wither.shoot", cloud, 1, SoundPitch.of(31));
            stage.sound("random.explode", cloud, 0.5f, SoundPitch.of(113));
            stage.sound("mob.skeleton.say", cloud, 1, SoundPitch.of(31));
            for (int corner = 0; corner < OrbitingSkull.GUARDS; corner++) {
                guards.add(OrbitingSkull.spawn(stage, origin, corner * 360.0 / OrbitingSkull.GUARDS));
            }
        });
        timeline.repeat(0, RISEN - 1, 1, skull::rise);
        timeline.repeat(1, LUNGE - 1, 1, index -> guards.forEach(guard -> guard.circle(index + 1)));
        timeline.repeat(0, GROUND_SMOKE_UNTIL, 1, tick -> groundSmoke(stage, random, origin));
        timeline.repeat(GROUND_SMOKE_UNTIL + 1, LUNGE - 1, 1, tick -> aura(stage, random, skull.head()));
        timeline.at(GROAN, () -> stage.sound("mob.wither.idle", origin, 0.5f, SoundPitch.of(94)));
        timeline.repeat(GrinningSkull.FIRST_GRIN, LUNGE - 1, 1, skull::grin);
        timeline.repeat(FIRST_CACKLE, LAST_CACKLE, CACKLE_EVERY, index ->
            stage.sound("mob.skeleton.hurt", origin.add(0, BONE_HEIGHT, 0), 0.6f, SoundPitch.of(MIN_CACKLE_PITCH + random.nextInt(MAX_CACKLE_PITCH - MIN_CACKLE_PITCH + 1))));
        for (int bone = 0; bone < BONES; bone++) {
            int at = FIRST_BONE + bone * BONE_EVERY;
            Actor[] dropped = new Actor[1];
            timeline.at(at, () -> dropped[0] = toss(stage, origin.add(0, BONE_HEIGHT, 0), Material.BONE, 0,
                Kit.horizontal(random.nextDouble() * 360, random.nextDouble() * BONE_REACH).add(0, BONE_LIFT, 0)));
            timeline.at(at + BONE_LIFE, () -> dropped[0].remove());
        }
        timeline.repeat(LUNGE, LUNGE + GrinningSkull.LUNGE_STEPS.length - 1, 1, skull::lunge);
        timeline.at(LUNGE, () -> {
            Vec head = skull.head();
            stage.sound("mob.ghast.scream", head, 1.5f, SoundPitch.of(37));
            stage.sound("mob.endermen.scream", head, 1, SoundPitch.of(31));
            stage.sound("mob.wither.spawn", head, 0.4f, SoundPitch.of(100));
            ball(stage, random, head, CLOUD_RADIUS, LUNGE_DUST, 0);
            guards.forEach(OrbitingSkull::remove);
        });
        List<Actor> pieces = new ArrayList<>();
        timeline.at(SHATTER, () -> {
            Vec center = origin.add(0, SHATTER_HEIGHT, 0);
            skull.remove();
            ball(stage, random, center, SHATTER_RADIUS, SHATTER_DUST, 1);
            stage.particle("SMOKE_LARGE", center, 15, new Vec(0.5, 0.5, 0.5), 0.02);
            stage.particle("EXPLOSION_LARGE", center, 3, new Vec(0.5, 0.5, 0.5), 1);
            stage.sound("mob.skeleton.death", center, 1.2f, SoundPitch.of(44));
            stage.sound("mob.zombie.woodbreak", center, 0.6f, SoundPitch.of(88));
            double start = random.nextDouble() * 360;
            for (int piece = 0; piece < PIECES; piece++) {
                Vec velocity = Kit.horizontal(start + piece * 360.0 / PIECES, Kit.between(random, PIECE_MIN_REACH, PIECE_MAX_REACH))
                    .add(0, Kit.between(random, PIECE_MIN_LIFT, PIECE_MAX_LIFT), 0);
                pieces.add(piece % SKULL_EVERY == 0
                    ? toss(stage, center, Material.SKULL_ITEM, OrbitingSkull.WITHER, velocity)
                    : toss(stage, center, Material.BONE, 0, velocity));
            }
        });
        timeline.at(LENGTH, () -> pieces.forEach(Actor::remove));
        timeline.lasts(LENGTH);
    }

    static Actor toss(Stage stage, Vec position, Material material, int data, Vec velocity) {
        Actor item = stage.item(position, material, data);
        item.velocity(velocity);
        return item;
    }

    private static void groundSmoke(Stage stage, RandomGenerator random, Vec origin) {
        stage.particle("SMOKE_LARGE", origin.add(0, 0.1, 0), 2, new Vec(0.3, 0.1, 0.3), 0.02);
        for (int dust = 0; dust < GROUND_DUST; dust++) {
            Vec spot = Kit.horizontal(random.nextDouble() * 360, random.nextDouble() * GROUND_RADIUS);
            Kit.dust(stage, origin.add(spot).add(0, random.nextDouble() * GROUND_RISE, 0), 0, 0, 0);
        }
    }

    private static void aura(Stage stage, RandomGenerator random, Vec head) {
        for (int dust = 0; dust < AURA_DUST; dust++) {
            Vec spot = Kit.horizontal(random.nextDouble() * 360, random.nextDouble() * AURA_REACH);
            Kit.dust(stage, head.add(spot).add(0, Kit.between(random, -AURA_RISE, AURA_RISE), 0), 0, 0, 0);
        }
    }

    private static void ball(Stage stage, RandomGenerator random, Vec center, double radius, int count, double shade) {
        for (int dust = 0; dust < count; dust++) {
            Vec direction = new Vec(Kit.between(random, -1, 1), Kit.between(random, -1, 1), Kit.between(random, -1, 1));
            Vec offset = direction.length() == 0 ? Vec.ZERO : direction.normalize().multiply(Math.cbrt(random.nextDouble()) * radius);
            Kit.dust(stage, center.add(offset), shade, shade, shade);
        }
    }
}

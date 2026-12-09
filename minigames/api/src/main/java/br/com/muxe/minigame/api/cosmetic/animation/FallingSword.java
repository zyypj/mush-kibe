package br.com.muxe.minigame.api.cosmetic.animation;

import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Actor;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Burst;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Pose;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Slot;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.StandStyle;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.List;
import java.util.random.RandomGenerator;
import org.bukkit.Material;

final class FallingSword {

    static final int FRAMES = 8;
    static final int LANDS_AFTER = FRAMES - 1;
    static final double BURIED = 1.03;
    static final double HAND = 0.16;
    static final double TIP = 1.13;
    static final double BLADE = 1.8;
    static final double GLOW_SPREAD = 0.25;
    static final double STUCK_BLADE = 0.5;
    static final double STUCK_SPREAD = 0.3;
    static final int FALLING_DUST = 3;
    static final int STUCK_DUST = 2;
    static final int ORB_EVERY = 2;
    static final int[] ORB_PITCHES = {68, 78, 88, 98};
    static final int FLAMES = 50;
    static final double FLAME_HEIGHT = 0.5;
    static final double FLAME_MIN = 0.25;
    static final double FLAME_MAX = 0.5;
    static final double FLAME_LIFT = 0.05;
    static final double ROCKET_HEIGHT = 1;
    static final double ROCKET_LIFT = 0.05;
    static final int DETONATE = 17;
    static final double SPARKLE_HEIGHT = 0.1;
    static final int SPARKLE_COUNT = 3;
    static final Vec SPARKLE_SPREAD = new Vec(0.2, 0.5, 0.2);
    static final Vec TIP_SPREAD = new Vec(0.05, 0.05, 0.05);
    static final double GOLD_RED = 1;
    static final double GOLD_GREEN = 0.843;
    static final double GOLD_BLUE = 0;
    static final int GOLD = 0xFFD700;
    static final int PALE_GOLD = 0xFFF4A3;
    static final Burst BURST = new Burst(Kit.BALL, List.of(GOLD, PALE_GOLD), List.of(Kit.WHITE), true, false);
    static final StandStyle STYLE = new StandStyle(true, false, true, false, false);
    static final Pose GRIP = Pose.STANDING.withRightArm(new Vec(80, 90, 0));

    private final Stage stage;
    private final RandomGenerator random;
    private final Vec ground;
    private final Vec facing;
    private final double height;
    private Actor stand;
    private Vec at;

    FallingSword(Stage stage, RandomGenerator random, Vec ground, Vec facing, double height) {
        this.stage = stage;
        this.random = random;
        this.ground = ground;
        this.facing = facing;
        this.height = height;
    }

    int fall(Timeline timeline, int start) {
        int landing = start + LANDS_AFTER;
        timeline.at(start, () -> stand = spawn(frame(0)));
        timeline.repeat(start + 1, landing, 1, index -> place(frame(index + 1)));
        timeline.repeat(start, landing, 1, index -> glow(index));
        timeline.at(landing, () -> land(timeline, landing));
        return landing;
    }

    Vec frame(int index) {
        double progress = (index + 1.0) / FRAMES;
        Vec right = new Vec(-facing.z(), 0, facing.x()).multiply(HAND);
        return ground.add(right).add(0, height * (1 - progress * progress) - BURIED, 0);
    }

    void glitter() {
        for (int dust = 0; dust < STUCK_DUST; dust++) {
            gold(ground.add(around(STUCK_SPREAD), STUCK_BLADE + Kit.between(random, -STUCK_SPREAD * 2, STUCK_SPREAD * 2), around(STUCK_SPREAD)));
        }
    }

    void sparkle(double above) {
        stage.particle("FIREWORKS_SPARK", ground.add(0, above, 0), SPARKLE_COUNT, SPARKLE_SPREAD, 0);
    }

    Vec ground() {
        return ground;
    }

    void remove() {
        if (stand != null) {
            stand.remove();
        }
    }

    private Actor spawn(Vec position) {
        at = position;
        Actor actor = stage.armorStand(position, Vec.ZERO.yawTowards(facing), STYLE);
        actor.equip(Slot.HAND, Material.GOLD_SWORD, 0);
        actor.pose(GRIP);
        return actor;
    }

    private void place(Vec position) {
        at = position;
        stand.teleport(position, Vec.ZERO.yawTowards(facing), 0);
    }

    private void glow(int index) {
        stage.particle("FIREWORKS_SPARK", at.add(0, TIP, 0), 1, TIP_SPREAD, 0);
        for (int dust = 0; dust < FALLING_DUST; dust++) {
            gold(at.add(around(GLOW_SPREAD), BLADE + around(GLOW_SPREAD), around(GLOW_SPREAD)));
        }
        if (index % ORB_EVERY == 0 && index / ORB_EVERY < ORB_PITCHES.length) {
            stage.sound("random.orb", ground, 0.5f, SoundPitch.of(ORB_PITCHES[index / ORB_EVERY]));
        }
    }

    private void land(Timeline timeline, int tick) {
        Vec flames = ground.add(0, FLAME_HEIGHT, 0);
        for (int flame = 0; flame < FLAMES; flame++) {
            Vec heading = Kit.horizontal(random.nextDouble() * 360, Kit.between(random, FLAME_MIN, FLAME_MAX)).add(0, random.nextDouble() * FLAME_LIFT, 0);
            stage.particle("FLAME", flames, 0, heading, 1);
        }
        Actor rocket = stage.firework(ground.add(0, ROCKET_HEIGHT, 0), List.of(BURST));
        rocket.velocity(new Vec(0, ROCKET_LIFT, 0));
        timeline.at(tick + 1, () -> rocket.status(DETONATE));
        timeline.at(tick + 2, rocket::remove);
    }

    private double around(double spread) {
        return Kit.between(random, -spread, spread);
    }

    private void gold(Vec position) {
        Kit.dust(stage, position, GOLD_RED, GOLD_GREEN, GOLD_BLUE);
    }
}

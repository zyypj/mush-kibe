package br.com.muxe.minigame.api.cosmetic.animation;

import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Actor;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Pose;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Slot;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.StandStyle;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import org.bukkit.Material;

final class GrinningSkull {

    static final StandStyle STYLE = new StandStyle(true, false, false, false, false);
    static final int SKELETON = 0;
    static final double BELOW = 2.656;
    static final double RISE = 2.19;
    static final int RISE_TICKS = 9;
    static final double SPIN = 720;
    static final double HEAD = 1.75;
    static final int FIRST_GRIN = 12;
    static final int GRIN_EVERY = 6;
    static final double[] GRIN = {347.5, 335, 335, 347.5, 0, 0};
    static final double SNARL = -25;
    static final double REACH = 1.2;
    static final double LIFT = 0.28;
    static final double[] LUNGE_STEPS = {0.79, 0.97, 1};

    private final Stage stage;
    private final Vec origin;
    private final Vec toward;
    private final float yaw;
    private Actor stand;
    private Vec feet;

    GrinningSkull(Stage stage, Vec origin, Vec toward) {
        this.stage = stage;
        this.origin = origin;
        this.toward = toward;
        this.yaw = Vec.ZERO.yawTowards(toward);
    }

    void rise(int tick) {
        double progress = eased(tick);
        Vec position = origin.add(0, RISE * progress - BELOW, 0);
        float turned = (float) (yaw + SPIN * (1 - progress));
        if (stand == null) {
            feet = position;
            stand = stage.armorStand(position, turned, STYLE);
            stand.equip(Slot.HELMET, Material.SKULL_ITEM, SKELETON);
            return;
        }
        move(position, turned);
    }

    void grin(int index) {
        double jaw = GRIN[index % GRIN_EVERY];
        stand.pose(Pose.STANDING.withHead(new Vec(jaw, 0, 0)));
    }

    void lunge(int step) {
        if (step == 0) {
            stand.pose(Pose.STANDING.withHead(new Vec(SNARL, 0, 0)));
        }
        double share = LUNGE_STEPS[step];
        move(rested().add(toward.multiply(REACH * share)).add(0, LIFT * share, 0), yaw);
    }

    Vec head() {
        return feet.add(0, HEAD, 0);
    }

    Vec rested() {
        return origin.add(0, RISE - BELOW, 0);
    }

    void remove() {
        stand.remove();
    }

    static double eased(int tick) {
        double left = 1 - Math.min(1, (tick + 1.0) / RISE_TICKS);
        return 1 - left * left * left;
    }

    private void move(Vec position, float turned) {
        feet = position;
        stand.teleport(position, turned, 0);
    }
}

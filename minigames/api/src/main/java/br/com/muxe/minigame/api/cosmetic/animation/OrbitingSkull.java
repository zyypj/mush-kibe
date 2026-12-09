package br.com.muxe.minigame.api.cosmetic.animation;

import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Actor;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Slot;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.StandStyle;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import org.bukkit.Material;

final class OrbitingSkull {

    static final StandStyle STYLE = new StandStyle(true, true, false, false, false);
    static final int GUARDS = 4;
    static final int WITHER = 1;
    static final double RADIUS = 1.19;
    static final double STEP = 18;
    static final double BELOW = 2;
    static final double RISE = 2.5;

    private final Actor stand;
    private final Vec origin;
    private final double start;

    private OrbitingSkull(Actor stand, Vec origin, double start) {
        this.stand = stand;
        this.origin = origin;
        this.start = start;
    }

    static OrbitingSkull spawn(Stage stage, Vec origin, double start) {
        Actor stand = stage.armorStand(position(origin, start, 0), (float) angle(start, 0), STYLE);
        stand.equip(Slot.HELMET, Material.SKULL_ITEM, WITHER);
        return new OrbitingSkull(stand, origin, start);
    }

    void circle(int tick) {
        stand.teleport(position(origin, start, tick), (float) angle(start, tick), 0);
    }

    void remove() {
        stand.remove();
    }

    static double angle(double start, int tick) {
        return start - STEP * (tick + 1);
    }

    static Vec position(Vec origin, double start, int tick) {
        double radians = Math.toRadians(angle(start, tick));
        double height = RISE * GrinningSkull.eased(tick) - BELOW;
        return origin.add(Math.cos(radians) * RADIUS, height, Math.sin(radians) * RADIUS);
    }
}

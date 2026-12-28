package br.com.muxe.minigame.duels.game.blocksumo;

import java.util.ArrayList;
import java.util.List;

public final class Jackhammer {

    public static final int WEAR = 44;

    private static final int RADIUS = 2;
    private static final int RIPPLE_TICKS = 3;
    private static final int FARTHEST_STEP = 3;

    private Jackhammer() {
    }

    public static List<Step> ripple() {
        List<Step> steps = new ArrayList<>();
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int y = -RADIUS; y <= RADIUS; y++) {
                for (int z = -RADIUS; z <= RADIUS; z++) {
                    steps.add(new Step(x, y, z, RIPPLE_TICKS * Math.min(FARTHEST_STEP, x * x + y * y + z * z)));
                }
            }
        }
        return steps;
    }

    public static boolean breaks(int durability, int maximum) {
        return durability + WEAR > maximum;
    }

    public record Step(int x, int y, int z, int delayTicks) {
    }
}

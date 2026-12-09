package br.com.muxe.minigame.api.cosmetic.animation;

import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Timeline;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.List;
import java.util.random.RandomGenerator;

final class Splash {

    static final List<Vec> WATER = List.of(
        rgb(30, 120, 224),
        rgb(58, 160, 240),
        rgb(94, 200, 255),
        rgb(143, 221, 255),
        rgb(200, 244, 255),
        rgb(255, 255, 255));
    static final double FLOOR = 0.1;
    static final int RIPPLE_TICKS = 24;
    static final double RIPPLE_GAP = 0.3;
    static final int MIN_POINTS = 6;
    static final double SWELL = 0.12;
    static final double SPARK_CHANCE = 0.035;
    static final double SPARK_ABOVE = 0.1;
    static final double HEIGHT_JITTER = 0.05;
    static final double LIFT_JITTER = 0.045;
    static final double JET_GAP = 0.22;
    static final int JET_RISE = 7;
    static final double COLUMN_DRAIN = 0.33;
    static final double HEAD_START = 1.72;
    static final double HEAD_LIFT = 0.16;
    static final double HEAD_GRAVITY = 0.03;
    static final int HEAD_TICKS = 13;

    private final Stage stage;
    private final Vec origin;
    private final RandomGenerator random;

    Splash(Stage stage, Vec origin, RandomGenerator random) {
        this.stage = stage;
        this.origin = origin;
        this.random = random;
    }

    static Vec rgb(int red, int green, int blue) {
        return new Vec(red / 255.0, green / 255.0, blue / 255.0);
    }

    static double rippleRadius(double radius, int step) {
        double left = 1 - (double) step / RIPPLE_TICKS;
        return radius * (1 - left * left);
    }

    static int points(double radius) {
        return Math.max(MIN_POINTS, (int) Math.round(2 * Math.PI * radius / RIPPLE_GAP));
    }

    static double head(int step) {
        return HEAD_START + HEAD_LIFT * step - HEAD_GRAVITY * step * (step - 1);
    }

    static double columnTop(int step) {
        return FLOOR + JET_GAP * (JET_RISE - 1) - COLUMN_DRAIN * step;
    }

    static int jetLength() {
        return JET_RISE + HEAD_TICKS;
    }

    void ripple(Timeline timeline, int start, double radius) {
        timeline.repeat(start, start + RIPPLE_TICKS - 1, 1, index -> ring(radius, index + 1));
    }

    void crown(Timeline timeline, int start, Crown crown) {
        double[] heights = new double[crown.points()];
        double[] lifts = new double[crown.points()];
        for (int point = 0; point < crown.points(); point++) {
            heights[point] = crown.height() + Kit.between(random, -HEIGHT_JITTER, HEIGHT_JITTER);
            lifts[point] = crown.lift() + Kit.between(random, -LIFT_JITTER, LIFT_JITTER);
        }
        timeline.repeat(start, start + crown.ticks() - 1, 1, step -> {
            double size = crown.radius() + crown.growth() * step;
            for (int point = 0; point < crown.points(); point++) {
                double height = heights[point] + lifts[point] * step - crown.gravity() * step * step;
                drop(origin.add(Kit.horizontal(360.0 * point / crown.points(), size)).add(0, height, 0));
            }
        });
    }

    void jet(Timeline timeline, int start) {
        timeline.repeat(start, start + JET_RISE - 1, 1, step -> column(FLOOR + JET_GAP * step));
        timeline.repeat(start + JET_RISE, start + jetLength() - 1, 1, step -> {
            drop(origin.add(0, head(step), 0));
            double top = columnTop(step);
            if (top >= FLOOR) {
                column(top);
            }
        });
    }

    private void ring(double radius, int step) {
        double size = rippleRadius(radius, step);
        int points = points(size);
        double shown = 1 - (double) step / (2 * RIPPLE_TICKS);
        double swell = SWELL * (1 - (double) step / RIPPLE_TICKS);
        for (int point = 0; point < points; point++) {
            if (random.nextDouble() >= shown) {
                continue;
            }
            Vec spot = origin.add(Kit.horizontal(360.0 * point / points, size)).add(0, FLOOR + random.nextDouble() * swell, 0);
            drop(spot);
            if (random.nextDouble() < SPARK_CHANCE) {
                stage.particle("FIREWORKS_SPARK", spot.add(0, SPARK_ABOVE, 0), 1, Vec.ZERO, 0);
            }
        }
    }

    private void column(double top) {
        int levels = (int) Math.floor((top - FLOOR) / JET_GAP + 1.0E-6);
        for (int level = 0; level <= levels; level++) {
            drop(origin.add(0, FLOOR + JET_GAP * level, 0));
        }
    }

    private void drop(Vec spot) {
        Vec color = WATER.get(random.nextInt(WATER.size()));
        Kit.dust(stage, spot, color.x(), color.y(), color.z());
    }

    record Crown(int points, double radius, double growth, double height, double lift, double gravity, int ticks) {
    }
}

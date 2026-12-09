package br.com.muxe.minigame.api.cosmetic.trail.effect;

import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Actor;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Pose;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Slot;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.StandStyle;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import br.com.muxe.minigame.api.cosmetic.animation.BirdsFinalKill;
import br.com.muxe.minigame.api.cosmetic.trail.Flight;
import br.com.muxe.minigame.api.cosmetic.trail.ProjectileTrail;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.random.RandomGenerator;

public final class BirdsTrail implements ProjectileTrail {

    public static final BirdsTrail PASSARINHOS = new BirdsTrail();

    public static final String ID = "passarinhos";
    public static final int PACKETS = 10;
    public static final int CYCLE = 4;
    public static final int LIFETIME = 6;
    public static final double PERCH = 0.94;
    public static final List<Vec> COLORS = List.of(
        ColorCycleTrail.rgb(209, 56, 47),
        ColorCycleTrail.rgb(86, 127, 196),
        ColorCycleTrail.rgb(254, 220, 93),
        ColorCycleTrail.rgb(100, 151, 233));

    private final Map<Stage, Deque<Perched>> perched = new WeakHashMap<>();

    @Override
    public String id() {
        return ID;
    }

    @Override
    public void tick(Flight flight, Stage stage, RandomGenerator random) {
        expire(stage, flight.age());
        int round = flight.age() / CYCLE;
        if (flight.age() % CYCLE < CYCLE - 1) {
            Vec color = color(flight.age());
            for (int packet = 0; packet < PACKETS; packet++) {
                stage.particle(ColorCycleTrail.DUST, flight.position(), 0, color, ColorCycleTrail.SPEED);
            }
            return;
        }
        if (round < BirdsFinalKill.BIRDS.size()) {
            perch(stage, flight, BirdsFinalKill.BIRDS.get(round).texture());
        }
    }

    @Override
    public void land(Flight flight, Stage stage, RandomGenerator random) {
        perched.remove(stage);
    }

    @Override
    public int linger() {
        return LIFETIME;
    }

    public static Vec color(int age) {
        return COLORS.get(age / CYCLE % COLORS.size());
    }

    public static float yaw(Vec velocity) {
        return (float) -Math.toDegrees(Math.atan2(velocity.x(), velocity.z()));
    }

    public static double climb(Vec velocity) {
        return Math.toDegrees(Math.atan2(velocity.y(), Math.hypot(velocity.x(), velocity.z())));
    }

    private void perch(Stage stage, Flight flight, String texture) {
        Actor bird = stage.armorStand(flight.position().add(0, -PERCH, 0), yaw(flight.velocity()), StandStyle.HIDDEN_SMALL);
        bird.equipSkull(Slot.HELMET, texture);
        bird.pose(Pose.STANDING.withHead(new Vec(climb(flight.velocity()), 0, 0)));
        perched.computeIfAbsent(stage, key -> new ArrayDeque<>()).addLast(new Perched(bird, flight.age() + LIFETIME));
    }

    private void expire(Stage stage, int age) {
        Deque<Perched> birds = perched.get(stage);
        while (birds != null && !birds.isEmpty() && birds.peekFirst().expiry() <= age) {
            birds.pollFirst().bird().remove();
        }
    }

    private record Perched(Actor bird, int expiry) {
    }
}

package br.com.muxe.minigame.api.cosmetic.animation;

import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Actor;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.BlockType;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Slot;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;
import org.bukkit.Material;

final class RisenSkeleton {

    static final double BURIED = 2.5;
    static final double RISE_STEP = 0.3125;
    static final int RISE_TICKS = 8;
    static final double EXPLODE_CHANCE = 0.35;
    static final int EARLIEST_FUSE = 27;
    static final int LATEST_FUSE = 45;
    static final int FUSE = 10;
    static final int RED_SPECKS = 4;
    static final double SPECK_REACH = 0.35;
    static final double SPECK_LOW = 0.15;
    static final double SPECK_HIGH = 2;
    static final int FUSE_SMOKE_EVERY = 5;
    static final double SHAKE = 0.06;
    static final double CHEST = 1.2;
    static final double TALK_CHANCE = 1.0 / 60;
    static final int LEAST_DROPS = 4;
    static final int MOST_DROPS = 6;
    static final double DROP_MIN_PUSH = 0.15;
    static final double DROP_MAX_PUSH = 0.3;
    static final double DROP_MIN_LIFT = 0.27;
    static final double DROP_MAX_LIFT = 0.34;
    static final int WITHER_SKULL = 1;

    private final Stage stage;
    private final RandomGenerator random;
    private final Vec ground;
    private final int fuse;
    private final int crumb;
    private final Actor body;
    private int age;

    RisenSkeleton(Stage stage, RandomGenerator random, Vec ground, Vec winner) {
        this.stage = stage;
        this.random = random;
        this.ground = ground;
        this.fuse = random.nextDouble() < EXPLODE_CHANCE ? EARLIEST_FUSE + random.nextInt(LATEST_FUSE - EARLIEST_FUSE + 1) : -1;
        BlockType floor = stage.type((int) Math.floor(ground.x()), (int) Math.floor(ground.y()) - 1, (int) Math.floor(ground.z()));
        this.crumb = Kit.blockId(floor.material(), floor.data());
        Vec start = rising(ground, 0);
        this.body = stage.mob("Skeleton", start, start.yawTowards(winner));
        body.equip(Slot.HAND, Material.STONE_SWORD, 0);
        stage.sound("dig.gravel", ground, 0.4f, 37 / 63f);
    }

    List<Actor> step(Vec winner) {
        age++;
        Vec position = rising(ground, age);
        if (priming()) {
            position = position.add(Kit.between(random, -SHAKE, SHAKE), 0, Kit.between(random, -SHAKE, SHAKE));
        }
        body.teleport(position, position.yawTowards(winner), 0);
        if (age <= RISE_TICKS) {
            stage.particle("BLOCK_CRACK", ground, 6, new Vec(0.3, 0.1, 0.3), 0.1, crumb);
            stage.particle("SMOKE_NORMAL", ground, 2, new Vec(0.3, 0.1, 0.3), 0.02);
        }
        if (random.nextDouble() < TALK_CHANCE) {
            stage.sound("mob.skeleton.say", position, 0.3f, 32 / 63f);
        }
        if (priming()) {
            fizz(position);
        }
        if (fuse > 0 && age == fuse + FUSE) {
            return explode(position);
        }
        return List.of();
    }

    boolean gone() {
        return body.removed();
    }

    void remove() {
        body.remove();
    }

    static Vec rising(Vec ground, int age) {
        return ground.add(0, -BURIED + RISE_STEP * Math.min(age, RISE_TICKS), 0);
    }

    private boolean priming() {
        return fuse > 0 && age >= fuse && age < fuse + FUSE;
    }

    private void fizz(Vec position) {
        if (age == fuse) {
            stage.sound("creeper.primed", position, 0.5f, 50 / 63f);
        }
        if ((age - fuse) % FUSE_SMOKE_EVERY == 0) {
            stage.particle("SMOKE_NORMAL", position.add(0, CHEST, 0), 3, new Vec(0.2, 0.5, 0.2), 0.02);
        }
        for (int speck = 0; speck < RED_SPECKS; speck++) {
            Vec offset = new Vec(Kit.between(random, -SPECK_REACH, SPECK_REACH), Kit.between(random, SPECK_LOW, SPECK_HIGH), Kit.between(random, -SPECK_REACH, SPECK_REACH));
            Kit.dust(stage, position.add(offset), 1, 0, 0);
        }
    }

    private List<Actor> explode(Vec position) {
        Vec chest = position.add(0, CHEST, 0);
        stage.particle("EXPLOSION_HUGE", chest, 1, Vec.ZERO, 1);
        stage.particle("SMOKE_LARGE", chest, 15, new Vec(0.4, 0.6, 0.4), 0.05);
        stage.sound("random.explode", chest, 0.7f, (float) Kit.between(random, 57 / 63f, 68 / 63f));
        stage.sound("mob.skeleton.death", chest, 0.3f, 31 / 63f);
        List<Actor> drops = new ArrayList<>();
        int count = LEAST_DROPS + random.nextInt(MOST_DROPS - LEAST_DROPS + 1);
        for (int drop = 0; drop < count; drop++) {
            Actor item = remains(chest);
            item.velocity(Kit.horizontal(random.nextDouble() * 360, Kit.between(random, DROP_MIN_PUSH, DROP_MAX_PUSH))
                .add(0, Kit.between(random, DROP_MIN_LIFT, DROP_MAX_LIFT), 0));
            drops.add(item);
        }
        body.remove();
        return drops;
    }

    private Actor remains(Vec chest) {
        return switch (random.nextInt(3)) {
            case 0 -> stage.item(chest, Material.SKULL_ITEM, WITHER_SKULL);
            case 1 -> stage.item(chest, Material.BONE, 0);
            default -> stage.item(chest, Material.COAL, 0);
        };
    }
}

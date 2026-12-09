package br.com.muxe.minigame.api.cosmetic.animation;

import br.com.muxe.core.bukkit.cosmetic.animation.Stage.Actor;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.StandStyle;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.random.RandomGenerator;
import org.bukkit.Material;

final class FallingAnvil {

    static final double HEIGHT = 25;
    static final double FIRST_FALL = 0.5;
    static final double FALL_STEP = 0.1;
    static final int FALL_TICKS = landing();
    static final int CLEAR_DELAY = 2;
    static final int FACING = 2;
    static final double SHADOW_ABOVE = 0.1;
    static final double DUST_ABOVE = 0.2;
    static final double CLOUD_ABOVE = 0.5;
    static final float LOWEST_PITCH = 53 / 63f;
    static final float HIGHEST_PITCH = 65 / 63f;

    private final Stage stage;
    private final Quarry quarry;
    private final RandomGenerator random;
    private final Vec ground;
    private final Actor stand;
    private final Actor anvil;
    private int age;

    FallingAnvil(Stage stage, Quarry quarry, RandomGenerator random, Vec ground) {
        this.stage = stage;
        this.quarry = quarry;
        this.random = random;
        this.ground = ground;
        this.stand = stage.armorStand(ground.add(0, HEIGHT, 0), 0, StandStyle.HIDDEN);
        this.anvil = stage.fallingBlock(ground.add(0, HEIGHT, 0), Material.ANVIL, FACING);
        anvil.ride(stand);
    }

    boolean step() {
        age++;
        if (age < FALL_TICKS) {
            stand.teleport(ground.add(0, height(age), 0), 0, 0);
            stage.particle("SMOKE_NORMAL", ground.add(0, SHADOW_ABOVE, 0), 3, new Vec(0.3, 0, 0.3), 0);
        } else if (age == FALL_TICKS) {
            stand.teleport(ground, 0, 0);
            impact();
        } else if (age == FALL_TICKS + CLEAR_DELAY) {
            stage.particle("CLOUD", ground.add(0, CLOUD_ABOVE, 0), 8, new Vec(0.3, 0.3, 0.3), 0.02);
            remove();
            return true;
        }
        return false;
    }

    void remove() {
        anvil.remove();
        stand.remove();
    }

    static double height(int steps) {
        return Math.max(0, HEIGHT - FIRST_FALL * steps - FALL_STEP * steps * (steps - 1) / 2);
    }

    private void impact() {
        Vec dust = ground.add(0, DUST_ABOVE, 0);
        stage.particle("BLOCK_DUST", dust, 10, new Vec(0.3, 0.1, 0.3), 0.1, Kit.blockId(Material.ANVIL, 0));
        stage.particle("CLOUD", dust, 4, new Vec(0.3, 0.1, 0.3), 0.05);
        stage.sound("random.anvil_land", ground, 0.5f, (float) Kit.between(random, LOWEST_PITCH, HIGHEST_PITCH));
        quarry.crush((int) Math.floor(ground.x()), (int) Math.floor(ground.y()) - 1, (int) Math.floor(ground.z()));
    }

    private static int landing() {
        int steps = 1;
        while (height(steps) > 0) {
            steps++;
        }
        return steps;
    }
}

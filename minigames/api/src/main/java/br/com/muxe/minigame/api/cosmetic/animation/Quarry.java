package br.com.muxe.minigame.api.cosmetic.animation;

import br.com.muxe.core.bukkit.cosmetic.animation.Stage.BlockChange;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage.BlockType;
import br.com.muxe.core.bukkit.cosmetic.animation.Stage;
import br.com.muxe.core.bukkit.cosmetic.animation.Vec;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.random.RandomGenerator;
import org.bukkit.Material;

final class Quarry {

    static final int[][] RIM = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    static final double TOP_PUSH = 0.15;
    static final double TOP_LIFT = 0.45;
    static final double DEEP_PUSH = 0.06;
    static final double DEEP_LIFT = 0.4;
    static final int CRUMBS = 8;
    static final int LANDING_CRUMBS = 12;
    static final Vec CRUMB_SPREAD = new Vec(0.3, 0.3, 0.3);
    static final float LANDING_VOLUME = 0.7f;
    static final float LOWEST_LANDING_PITCH = 52 / 63f;
    static final float HIGHEST_LANDING_PITCH = 72 / 63f;

    private final Stage stage;
    private final RandomGenerator random;
    private final Set<Long> dug = new HashSet<>();
    private final List<Throw> waiting = new ArrayList<>();
    private final List<Piece> flying = new ArrayList<>();

    Quarry(Stage stage, RandomGenerator random) {
        this.stage = stage;
        this.random = random;
    }

    boolean solid(int x, int y, int z) {
        return !dug.contains(key(x, y, z)) && stage.solid(x, y, z);
    }

    void crush(int x, int y, int z) {
        List<BlockChange> changes = new ArrayList<>();
        BlockType top = take(x, y, z, changes);
        BlockType deep = take(x, y - 1, z, changes);
        for (int[] side : RIM) {
            take(x + side[0], y, z + side[1], changes);
        }
        if (changes.isEmpty()) {
            return;
        }
        stage.blocks(changes);
        throwLater(top, new Vec(x + 0.5, y, z + 0.5), TOP_PUSH, TOP_LIFT);
        throwLater(deep, new Vec(x + 0.5, y - 1, z + 0.5), DEEP_PUSH, DEEP_LIFT);
    }

    void update() {
        flying.removeIf(piece -> {
            if (!piece.debris().step(this::solid)) {
                return false;
            }
            land(piece);
            return true;
        });
        for (Throw due : waiting) {
            flying.add(new Piece(Debris.launch(stage, due.spot(), due.type(), due.velocity()), due.type()));
        }
        waiting.clear();
    }

    void clear() {
        flying.forEach(piece -> piece.debris().remove());
        flying.clear();
        waiting.clear();
    }

    int flying() {
        return flying.size();
    }

    static String landingSound(Material material) {
        return material == Material.WOOL ? "dig.cloth" : "dig.stone";
    }

    private BlockType take(int x, int y, int z, List<BlockChange> changes) {
        if (!solid(x, y, z)) {
            return null;
        }
        BlockType type = stage.type(x, y, z);
        stage.particle("BLOCK_DUST", new Vec(x + 0.5, y + 0.5, z + 0.5), CRUMBS, CRUMB_SPREAD, 0.1, Kit.blockId(type.material(), type.data()));
        dug.add(key(x, y, z));
        changes.add(new BlockChange(x, y, z, Material.AIR, 0));
        return type;
    }

    private void throwLater(BlockType type, Vec spot, double push, double lift) {
        if (type == null) {
            return;
        }
        Vec velocity = Kit.horizontal(random.nextDouble() * 360, push).add(0, lift, 0);
        waiting.add(new Throw(type, spot, velocity));
    }

    private void land(Piece piece) {
        BlockType type = piece.type();
        stage.particle("BLOCK_DUST", piece.debris().position(), LANDING_CRUMBS, CRUMB_SPREAD, 0.1, Kit.blockId(type.material(), type.data()));
        float pitch = (float) Kit.between(random, LOWEST_LANDING_PITCH, HIGHEST_LANDING_PITCH);
        stage.sound(landingSound(type.material()), piece.debris().position(), LANDING_VOLUME, pitch);
    }

    private static long key(int x, int y, int z) {
        return ((long) x & 0x3FFFFFF) << 38 | ((long) z & 0x3FFFFFF) << 12 | (y & 0xFFF);
    }

    private record Throw(BlockType type, Vec spot, Vec velocity) {
    }

    private record Piece(Debris debris, BlockType type) {
    }
}

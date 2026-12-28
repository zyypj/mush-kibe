package br.com.muxe.minigame.duels.match.blocksumo;

import br.com.muxe.core.bukkit.effect.ColoredDust;
import br.com.muxe.core.bukkit.effect.ParticleColor;
import br.com.muxe.minigame.api.runtime.MatchRuntime;
import br.com.muxe.minigame.duels.game.blocksumo.BlockZone;
import br.com.muxe.minigame.duels.match.DuelMatch;
import br.com.muxe.minigame.engine.setup.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;

final class BlockZones {

    private static final ParticleColor RED = new ParticleColor(255, 0, 0);
    private static final int OPENING_PULSES = 3;
    private static final int PULSE_TICKS = 10;

    private final MatchRuntime<DuelMatch> runtime;
    private final RainbowBlocks blocks;
    private final int lifeTicks;
    private final List<Open> open = new ArrayList<>();

    BlockZones(MatchRuntime<DuelMatch> runtime, RainbowBlocks blocks, int lifeTicks) {
        this.runtime = runtime;
        this.blocks = blocks;
        this.lifeTicks = lifeTicks;
    }

    void open(Location feet) {
        World world = feet.getWorld();
        BlockZone zone = BlockZone.around(feet.getBlockX(), feet.getBlockY(), feet.getBlockZ());
        open.add(new Open(zone, world));
        for (Point point : zone.region().blocks()) {
            Block block = world.getBlockAt(point.blockX(), point.blockY(), point.blockZ());
            if (blocks.isPlaced(block)) {
                blocks.fade(block, BlockZone.AGE_OF_CAUGHT_BLOCKS);
            }
        }
    }

    boolean caught(Block block) {
        Optional<Open> zone = open.stream().filter(entry -> entry.zone.contains(block.getX(), block.getY(), block.getZ())).findFirst();
        zone.ifPresent(this::showWalls);
        return zone.isPresent();
    }

    void tick() {
        for (Open entry : open) {
            if (entry.age % PULSE_TICKS == 0 && entry.age / PULSE_TICKS < OPENING_PULSES) {
                showWalls(entry);
            }
            entry.age++;
        }
        open.removeIf(entry -> entry.age >= lifeTicks);
    }

    private void showWalls(Open entry) {
        for (Point point : entry.zone.walls()) {
            ColoredDust.show(runtime.onlinePlayers(), new Location(entry.world, point.x(), point.y(), point.z()), RED);
        }
    }

    private static final class Open {

        private final BlockZone zone;
        private final World world;
        private int age;

        private Open(BlockZone zone, World world) {
            this.zone = zone;
            this.world = world;
        }
    }
}

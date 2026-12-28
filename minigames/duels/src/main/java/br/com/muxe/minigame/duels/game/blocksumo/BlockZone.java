package br.com.muxe.minigame.duels.game.blocksumo;

import br.com.muxe.minigame.duels.arena.Region;
import br.com.muxe.minigame.engine.setup.Point;
import java.util.ArrayList;
import java.util.List;

public record BlockZone(Region region) {

    public static final int AGE_OF_CAUGHT_BLOCKS = 80;
    public static final int AGE_OF_NEW_BLOCKS = 60;

    private static final int REACH = 2;
    private static final int BELOW = 1;
    private static final int ABOVE = 3;

    public static BlockZone around(int x, int y, int z) {
        return new BlockZone(new Region(x - REACH, y - BELOW, z - REACH, x + REACH, y + ABOVE, z + REACH));
    }

    public boolean contains(int x, int y, int z) {
        return region.contains(x, y, z);
    }

    public List<Point> walls() {
        List<Point> walls = new ArrayList<>();
        int endX = region.maxX() + 1;
        int endZ = region.maxZ() + 1;
        for (int x = region.minX(); x <= endX; x++) {
            for (int z = region.minZ(); z <= endZ; z++) {
                if (x != region.minX() && x != endX && z != region.minZ() && z != endZ) {
                    continue;
                }
                for (int y = region.minY(); y <= region.maxY() + 1; y++) {
                    walls.add(new Point(x, y, z, 0, 0));
                }
            }
        }
        return walls;
    }
}

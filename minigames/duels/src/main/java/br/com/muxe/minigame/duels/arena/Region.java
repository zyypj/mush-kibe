package br.com.muxe.minigame.duels.arena;

import br.com.muxe.minigame.engine.setup.Point;
import java.util.ArrayList;
import java.util.List;

public record Region(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {

    public static Region between(Point first, Point second) {
        return new Region(
            Math.min(first.blockX(), second.blockX()),
            Math.min(first.blockY(), second.blockY()),
            Math.min(first.blockZ(), second.blockZ()),
            Math.max(first.blockX(), second.blockX()),
            Math.max(first.blockY(), second.blockY()),
            Math.max(first.blockZ(), second.blockZ())
        );
    }

    public static Region of(List<Point> corners) {
        if (corners.size() != 2) {
            throw new IllegalArgumentException("A region needs two corners, got " + corners.size());
        }
        return between(corners.get(0), corners.get(1));
    }

    public List<Point> blocks() {
        List<Point> blocks = new ArrayList<>();
        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    blocks.add(Point.block(x, y, z));
                }
            }
        }
        return blocks;
    }

    public Region grow(int radius) {
        return new Region(minX - radius, minY - radius, minZ - radius, maxX + radius, maxY + radius, maxZ + radius);
    }

    public boolean contains(int x, int y, int z) {
        return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
    }
}

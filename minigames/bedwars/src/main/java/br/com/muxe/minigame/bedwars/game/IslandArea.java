package br.com.muxe.minigame.bedwars.game;

import java.util.random.RandomGenerator;

public final class IslandArea {

    private final int minX;
    private final int minZ;
    private final int width;
    private final int depth;
    private final boolean[] inside;
    private final int bottom;
    private final int ceiling;
    private final int[] surfaceX;
    private final int[] surfaceZ;
    private final int[] surfaceTop;

    private IslandArea(int minX, int minZ, int width, int depth, boolean[] inside, int bottom, int ceiling, int[] surfaceX, int[] surfaceZ, int[] surfaceTop) {
        this.minX = minX;
        this.minZ = minZ;
        this.width = width;
        this.depth = depth;
        this.inside = inside;
        this.bottom = bottom;
        this.ceiling = ceiling;
        this.surfaceX = surfaceX;
        this.surfaceZ = surfaceZ;
        this.surfaceTop = surfaceTop;
    }

    public static IslandArea of(IslandShape shape, Bounds bounds, int offsetX, int offsetZ) {
        int margin = Math.max(0, bounds.margin());
        int width = shape.width() + margin * 2;
        int depth = shape.depth() + margin * 2;
        boolean[] inside = new boolean[width * depth];
        int columns = shape.columns();
        int[] surfaceX = new int[columns];
        int[] surfaceZ = new int[columns];
        int[] surfaceTop = new int[columns];
        int highest = shape.floor();
        int next = 0;
        for (int localX = 0; localX < shape.width(); localX++) {
            for (int localZ = 0; localZ < shape.depth(); localZ++) {
                int top = shape.top(localX, localZ);
                if (top < 0) {
                    continue;
                }
                highest = Math.max(highest, top);
                surfaceX[next] = shape.minX() + localX + offsetX;
                surfaceZ[next] = shape.minZ() + localZ + offsetZ;
                surfaceTop[next] = top;
                next++;
                for (int dx = 0; dx <= margin * 2; dx++) {
                    for (int dz = 0; dz <= margin * 2; dz++) {
                        inside[(localX + dx) * depth + localZ + dz] = true;
                    }
                }
            }
        }
        return new IslandArea(shape.minX() - margin + offsetX, shape.minZ() - margin + offsetZ, width, depth, inside,
            shape.floor() - bounds.below(), highest + bounds.above(), surfaceX, surfaceZ, surfaceTop);
    }

    public boolean contains(double x, double y, double z) {
        if (y < bottom || y > ceiling + 1) {
            return false;
        }
        int localX = (int) Math.floor(x) - minX;
        int localZ = (int) Math.floor(z) - minZ;
        return localX >= 0 && localX < width && localZ >= 0 && localZ < depth && inside[localX * depth + localZ];
    }

    public int columns() {
        return surfaceTop.length;
    }

    public Spot random(RandomGenerator random, double height) {
        int pick = random.nextInt(surfaceTop.length);
        return new Spot(surfaceX[pick] + random.nextDouble(), surfaceTop[pick] + 1 + random.nextDouble() * height, surfaceZ[pick] + random.nextDouble());
    }

    public record Bounds(int margin, int above, int below) {
    }

    public record Spot(double x, double y, double z) {
    }
}

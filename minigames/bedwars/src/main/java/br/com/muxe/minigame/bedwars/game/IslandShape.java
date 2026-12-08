package br.com.muxe.minigame.bedwars.game;

import br.com.muxe.minigame.engine.setup.SetupBlocks;
import java.util.Arrays;
import java.util.Base64;
import java.util.BitSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record IslandShape(int minX, int minZ, int width, int depth, int floor, byte[] heights) {

    public static final int WORLD_HEIGHT = 256;

    private static final String VERSION = "1";
    private static final String SEPARATOR = ":";
    private static final int FIELDS = 7;
    private static final int MAX_HEIGHT = 255;

    public IslandShape {
        Objects.requireNonNull(heights, "heights");
        if (width <= 0 || depth <= 0 || heights.length != width * depth) {
            throw new IllegalArgumentException("An island of " + width + "x" + depth + " needs " + width * depth + " heights, got " + heights.length);
        }
        heights = heights.clone();
    }

    public static Optional<IslandShape> scan(SetupBlocks blocks, Scan scan) {
        int startY = -1;
        for (int depth = 0; depth <= scan.startDepth() && startY < 0; depth++) {
            int y = scan.y() - depth;
            if (y >= 0 && y < WORLD_HEIGHT && blocks.solid(scan.x(), y, scan.z())) {
                startY = y;
            }
        }
        if (startY < 0) {
            return Optional.empty();
        }
        int side = scan.radius() * 2 + 1;
        int originX = scan.x() - scan.radius();
        int originZ = scan.z() - scan.radius();
        boolean[] owned = owned(scan, side, originX, originZ);
        int[] tops = new int[side * side];
        int[] bottoms = new int[side * side];
        Arrays.fill(tops, -1);
        Arrays.fill(bottoms, WORLD_HEIGHT);
        BitSet visited = new BitSet(side * side * WORLD_HEIGHT);
        int[] queue = new int[Math.max(1, scan.maxBlocks())];
        int head = 0;
        int tail = 0;
        int start = index(scan.radius(), startY, scan.radius(), side);
        visited.set(start);
        queue[tail++] = start;
        while (head < tail) {
            int current = queue[head++];
            int y = current % WORLD_HEIGHT;
            int column = current / WORLD_HEIGHT;
            tops[column] = Math.max(tops[column], y);
            bottoms[column] = Math.min(bottoms[column], y);
            int localX = column / side;
            int localZ = column % side;
            for (int dx = -1; dx <= 1; dx++) {
                int nx = localX + dx;
                if (nx < 0 || nx >= side) {
                    continue;
                }
                for (int dz = -1; dz <= 1; dz++) {
                    int nz = localZ + dz;
                    if (nz < 0 || nz >= side || !owned[nx * side + nz]) {
                        continue;
                    }
                    for (int dy = -1; dy <= 1; dy++) {
                        int ny = y + dy;
                        if (ny < 0 || ny >= WORLD_HEIGHT) {
                            continue;
                        }
                        int next = index(nx, ny, nz, side);
                        if (visited.get(next)) {
                            continue;
                        }
                        visited.set(next);
                        if (tail < queue.length && blocks.solid(originX + nx, ny, originZ + nz)) {
                            queue[tail++] = next;
                        }
                    }
                }
            }
        }
        return Optional.of(trim(tops, bottoms, side, originX, originZ));
    }

    public static IslandShape circle(int x, int y, int z, int radius) {
        int side = radius * 2 + 1;
        byte[] heights = new byte[side * side];
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz <= radius * radius) {
                    heights[(dx + radius) * side + dz + radius] = 1;
                }
            }
        }
        return new IslandShape(x - radius, z - radius, side, side, y - 1, heights);
    }

    public int top(int localX, int localZ) {
        int height = Byte.toUnsignedInt(heights[localX * depth + localZ]);
        return height == 0 ? -1 : floor + height - 1;
    }

    public int columns() {
        int count = 0;
        for (byte height : heights) {
            if (height != 0) {
                count++;
            }
        }
        return count;
    }

    public byte[] heights() {
        return heights.clone();
    }

    public String encode() {
        return String.join(SEPARATOR, VERSION, Integer.toString(minX), Integer.toString(minZ), Integer.toString(width), Integer.toString(depth),
            Integer.toString(floor), Base64.getEncoder().encodeToString(heights));
    }

    public static Optional<IslandShape> decode(String text) {
        if (text == null) {
            return Optional.empty();
        }
        String[] fields = text.split(SEPARATOR, -1);
        if (fields.length != FIELDS || !fields[0].equals(VERSION)) {
            return Optional.empty();
        }
        try {
            return Optional.of(new IslandShape(Integer.parseInt(fields[1]), Integer.parseInt(fields[2]), Integer.parseInt(fields[3]), Integer.parseInt(fields[4]),
                Integer.parseInt(fields[5]), Base64.getDecoder().decode(fields[6])));
        } catch (IllegalArgumentException invalid) {
            return Optional.empty();
        }
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof IslandShape shape && minX == shape.minX && minZ == shape.minZ && width == shape.width && depth == shape.depth
            && floor == shape.floor && Arrays.equals(heights, shape.heights);
    }

    @Override
    public int hashCode() {
        return Objects.hash(minX, minZ, width, depth, floor, Arrays.hashCode(heights));
    }

    @Override
    public String toString() {
        return "IslandShape[" + width + "x" + depth + " at " + minX + ", " + minZ + ", " + columns() + " columns]";
    }

    private static boolean[] owned(Scan scan, int side, int originX, int originZ) {
        boolean[] owned = new boolean[side * side];
        double limit = (double) scan.radius() * scan.radius();
        for (int localX = 0; localX < side; localX++) {
            for (int localZ = 0; localZ < side; localZ++) {
                double x = originX + localX + 0.5;
                double z = originZ + localZ + 0.5;
                double own = distance(x, z, scan.x() + 0.5, scan.z() + 0.5);
                owned[localX * side + localZ] = own <= limit && scan.others().stream().allMatch(other -> distance(x, z, other.x(), other.z()) > own);
            }
        }
        return owned;
    }

    private static IslandShape trim(int[] tops, int[] bottoms, int side, int originX, int originZ) {
        int lowX = side;
        int highX = -1;
        int lowZ = side;
        int highZ = -1;
        int floor = WORLD_HEIGHT;
        for (int column = 0; column < tops.length; column++) {
            if (tops[column] < 0) {
                continue;
            }
            lowX = Math.min(lowX, column / side);
            highX = Math.max(highX, column / side);
            lowZ = Math.min(lowZ, column % side);
            highZ = Math.max(highZ, column % side);
            floor = Math.min(floor, bottoms[column]);
        }
        int width = highX - lowX + 1;
        int depth = highZ - lowZ + 1;
        byte[] heights = new byte[width * depth];
        for (int localX = 0; localX < width; localX++) {
            for (int localZ = 0; localZ < depth; localZ++) {
                int top = tops[(lowX + localX) * side + lowZ + localZ];
                if (top >= 0) {
                    heights[localX * depth + localZ] = (byte) Math.min(MAX_HEIGHT, top - floor + 1);
                }
            }
        }
        return new IslandShape(originX + lowX, originZ + lowZ, width, depth, floor, heights);
    }

    private static int index(int localX, int y, int localZ, int side) {
        return (localX * side + localZ) * WORLD_HEIGHT + y;
    }

    private static double distance(double x, double z, double otherX, double otherZ) {
        double dx = x - otherX;
        double dz = z - otherZ;
        return dx * dx + dz * dz;
    }

    public record Spot(double x, double z) {
    }

    public record Scan(int x, int y, int z, int radius, List<Spot> others, int maxBlocks, int startDepth) {

        public Scan {
            others = List.copyOf(others);
        }
    }
}

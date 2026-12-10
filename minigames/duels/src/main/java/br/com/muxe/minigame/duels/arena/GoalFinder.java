package br.com.muxe.minigame.duels.arena;

import br.com.muxe.minigame.engine.setup.Point;
import br.com.muxe.minigame.engine.team.TeamColor;
import br.com.muxe.minigame.engine.world.map.ChunkData;
import br.com.muxe.minigame.engine.world.map.MapTemplate;
import br.com.muxe.minigame.engine.world.map.SectionData;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class GoalFinder {

    public static final int END_PORTAL = 119;

    private static final int SECTION_HEIGHT = 16;
    private static final int CHUNK_WIDTH = 16;
    private static final int DEPTH_BELOW = 3;
    private static final double LABEL_HEIGHT = 3.3;

    private GoalFinder() {
    }

    public static Map<TeamColor, BridgeGoal> find(MapTemplate map, Map<TeamColor, Point> spawns) {
        return assign(portals(map), spawns);
    }

    public static List<Point> portals(MapTemplate map) {
        List<Point> found = new ArrayList<>();
        if (map == null) {
            return found;
        }
        for (long key : map.keys()) {
            ChunkData chunk = map.chunk(ChunkData.keyX(key), ChunkData.keyZ(key)).orElse(null);
            if (chunk == null) {
                continue;
            }
            for (SectionData section : chunk.sections()) {
                for (int y = 0; y < SECTION_HEIGHT; y++) {
                    for (int z = 0; z < CHUNK_WIDTH; z++) {
                        for (int x = 0; x < CHUNK_WIDTH; x++) {
                            if (section.id(x, y, z) == END_PORTAL) {
                                found.add(Point.block(chunk.x() * CHUNK_WIDTH + x, section.y() * SECTION_HEIGHT + y, chunk.z() * CHUNK_WIDTH + z));
                            }
                        }
                    }
                }
            }
        }
        return found;
    }

    public static Map<TeamColor, BridgeGoal> assign(List<Point> portals, Map<TeamColor, Point> spawns) {
        Map<TeamColor, BridgeGoal> goals = new LinkedHashMap<>();
        Map<TeamColor, Double> distances = new LinkedHashMap<>();
        if (spawns.isEmpty()) {
            return goals;
        }
        for (List<Point> group : groups(portals)) {
            Region area = bounds(group);
            double centerX = (area.minX() + area.maxX() + 1) / 2.0;
            double centerZ = (area.minZ() + area.maxZ() + 1) / 2.0;
            TeamColor nearest = null;
            double best = Double.MAX_VALUE;
            for (Map.Entry<TeamColor, Point> spawn : spawns.entrySet()) {
                double dx = spawn.getValue().x() - centerX;
                double dy = spawn.getValue().y() - area.maxY();
                double dz = spawn.getValue().z() - centerZ;
                double distance = dx * dx + dy * dy + dz * dz;
                if (distance < best) {
                    best = distance;
                    nearest = spawn.getKey();
                }
            }
            if (distances.containsKey(nearest) && distances.get(nearest) <= best) {
                continue;
            }
            distances.put(nearest, best);
            Region region = new Region(area.minX(), area.minY() - DEPTH_BELOW, area.minZ(), area.maxX(), area.maxY(), area.maxZ());
            Point label = new Point(centerX, area.maxY() + LABEL_HEIGHT, centerZ, 0, 0);
            goals.put(nearest, new BridgeGoal(region, label));
        }
        return goals;
    }

    private static Region bounds(List<Point> group) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;
        for (Point block : group) {
            minX = Math.min(minX, block.blockX());
            minY = Math.min(minY, block.blockY());
            minZ = Math.min(minZ, block.blockZ());
            maxX = Math.max(maxX, block.blockX());
            maxY = Math.max(maxY, block.blockY());
            maxZ = Math.max(maxZ, block.blockZ());
        }
        return new Region(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private static List<List<Point>> groups(List<Point> portals) {
        Set<Long> left = new HashSet<>();
        Map<Long, Point> byKey = new LinkedHashMap<>();
        for (Point portal : portals) {
            long key = key(portal.blockX(), portal.blockY(), portal.blockZ());
            byKey.put(key, portal);
            left.add(key);
        }
        List<List<Point>> groups = new ArrayList<>();
        for (Map.Entry<Long, Point> start : byKey.entrySet()) {
            if (!left.remove(start.getKey())) {
                continue;
            }
            List<Point> group = new ArrayList<>();
            Deque<Point> open = new ArrayDeque<>();
            open.add(start.getValue());
            while (!open.isEmpty()) {
                Point current = open.poll();
                group.add(current);
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            long next = key(current.blockX() + dx, current.blockY() + dy, current.blockZ() + dz);
                            if (left.remove(next)) {
                                open.add(byKey.get(next));
                            }
                        }
                    }
                }
            }
            groups.add(group);
        }
        return groups;
    }

    private static long key(int x, int y, int z) {
        return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | (y & 0xFFF);
    }
}

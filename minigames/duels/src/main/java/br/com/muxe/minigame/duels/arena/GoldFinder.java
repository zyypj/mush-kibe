package br.com.muxe.minigame.duels.arena;

import br.com.muxe.minigame.engine.setup.Point;
import br.com.muxe.minigame.engine.world.map.MapTemplate;
import java.util.Collection;
import java.util.Comparator;
import java.util.Optional;

public final class GoldFinder {

    public static final int GOLD_BLOCK = 41;

    private GoldFinder() {
    }

    public static Optional<Point> find(MapTemplate map, Collection<Point> spawns) {
        if (spawns.isEmpty()) {
            return Optional.empty();
        }
        Point center = new Point(
            spawns.stream().mapToDouble(Point::x).average().orElse(0),
            spawns.stream().mapToDouble(Point::y).average().orElse(0),
            spawns.stream().mapToDouble(Point::z).average().orElse(0),
            0, 0);
        return BlockFinder.find(map, GOLD_BLOCK).stream().min(Comparator.comparingDouble(center::distanceSquared));
    }
}

package br.com.muxe.minigame.bedwars.arena;

import br.com.muxe.minigame.bedwars.game.IslandShape;
import br.com.muxe.minigame.bedwars.settings.IslandRules;
import br.com.muxe.minigame.engine.setup.ArenaDraft;
import br.com.muxe.minigame.engine.setup.Point;
import br.com.muxe.minigame.engine.setup.SetupBlocks;
import br.com.muxe.minigame.engine.team.TeamColor;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;

public final class IslandDetection {

    public static final String KEY = "island";

    private IslandDetection() {
    }

    public static String key(TeamColor team) {
        return KEY + "." + team.id();
    }

    public static BiConsumer<ArenaDraft, SetupBlocks> deriver(IslandRules rules) {
        return (draft, blocks) -> derive(draft, blocks, rules);
    }

    public static void derive(ArenaDraft draft, SetupBlocks blocks, IslandRules rules) {
        List<IslandShape.Spot> generators = new ArrayList<>();
        draft.points(BedWarsSchema.DIAMOND, null).forEach(point -> generators.add(spot(point)));
        draft.points(BedWarsSchema.EMERALD, null).forEach(point -> generators.add(spot(point)));
        for (TeamColor team : draft.teams()) {
            Optional<Point> spawn = spawn(draft, team);
            if (spawn.isEmpty()) {
                draft.removeData(key(team));
                continue;
            }
            List<IslandShape.Spot> others = new ArrayList<>(generators);
            draft.teams().stream().filter(other -> other != team).forEach(other -> spawn(draft, other).ifPresent(point -> others.add(spot(point))));
            IslandShape.Scan scan = new IslandShape.Scan(spawn.get().blockX(), spawn.get().blockY(), spawn.get().blockZ(), rules.scanRadius(), others,
                rules.maxBlocks(), rules.startDepth());
            IslandShape.scan(blocks, scan).ifPresentOrElse(shape -> draft.putData(key(team), shape.encode()), () -> draft.removeData(key(team)));
        }
    }

    public static Map<TeamColor, IslandShape> read(ArenaDraft draft) {
        Map<TeamColor, IslandShape> islands = new LinkedHashMap<>();
        for (TeamColor team : draft.teams()) {
            draft.data(key(team)).flatMap(IslandShape::decode).ifPresent(shape -> islands.put(team, shape));
        }
        return Map.copyOf(islands);
    }

    private static Optional<Point> spawn(ArenaDraft draft, TeamColor team) {
        return draft.points(BedWarsSchema.SPAWN, team).stream().findFirst();
    }

    private static IslandShape.Spot spot(Point point) {
        return new IslandShape.Spot(point.x(), point.z());
    }
}

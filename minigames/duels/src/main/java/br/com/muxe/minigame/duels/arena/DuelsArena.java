package br.com.muxe.minigame.duels.arena;

import br.com.muxe.minigame.api.arena.ArenaView;
import br.com.muxe.minigame.api.match.MatchArena;
import br.com.muxe.minigame.engine.arena.LoadedArena;
import br.com.muxe.minigame.engine.setup.Point;
import br.com.muxe.minigame.engine.team.TeamColor;
import br.com.muxe.minigame.engine.world.map.MapTemplate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;

public record DuelsArena(
    String name,
    String displayName,
    String mode,
    MapTemplate map,
    Point waitingSpawn,
    List<Point> waitingArea,
    Point spectator,
    int voidY,
    OptionalInt buildLimit,
    Map<TeamColor, Point> spawns,
    Map<TeamColor, BridgeGoal> goals,
    Map<TeamColor, Region> cages,
    Map<TeamColor, Point> beds,
    Optional<Point> goldBlock
) implements MatchArena {

    public DuelsArena {
        waitingArea = List.copyOf(waitingArea);
        spawns = Collections.unmodifiableMap(new LinkedHashMap<>(spawns));
        goals = Collections.unmodifiableMap(new LinkedHashMap<>(goals));
        cages = Collections.unmodifiableMap(new LinkedHashMap<>(cages));
        beds = Collections.unmodifiableMap(new LinkedHashMap<>(beds));
    }

    public static DuelsArena from(LoadedArena loaded) {
        ArenaView arena = new ArenaView(loaded.arena());
        Map<TeamColor, Region> cages = new LinkedHashMap<>();
        Map<TeamColor, Point> beds = new LinkedHashMap<>();
        for (TeamColor team : arena.teams()) {
            List<Point> cage = arena.points(DuelsSchema.CAGE, team);
            if (cage.size() == 2) {
                cages.put(team, Region.of(cage));
            }
            arena.points(DuelsSchema.BED, team).stream().findFirst().ifPresent(bed -> beds.put(team, bed));
        }
        Map<TeamColor, Point> spawns = arena.perTeam(team -> arena.point(DuelsSchema.SPAWN, team));
        return new DuelsArena(
            arena.name(),
            arena.displayName(),
            arena.mode(),
            loaded.map(),
            arena.point(DuelsSchema.WAITING_SPAWN),
            arena.points(DuelsSchema.WAITING_AREA),
            arena.point(DuelsSchema.SPECTATOR),
            arena.height(DuelsSchema.VOID),
            arena.optionalHeight(DuelsSchema.BUILD_LIMIT),
            spawns,
            GoalFinder.find(loaded.map(), spawns),
            cages,
            beds,
            GoldFinder.find(loaded.map(), spawns.values())
        );
    }

    @Override
    public List<TeamColor> teamColors() {
        return List.copyOf(spawns.keySet());
    }

    @Override
    public Point spawn(TeamColor team) {
        return spawns.get(team);
    }

    public boolean nearGoal(int x, int y, int z, int radius) {
        return radius > 0 && goals.values().stream().anyMatch(goal -> goal.region().grow(radius).contains(x, y, z));
    }

    public boolean nearSpawn(int x, int y, int z, int radius) {
        return radius > 0 && spawns.values().stream().anyMatch(spawn -> Region.between(spawn, spawn).grow(radius).contains(x, y, z));
    }

    public Optional<TeamColor> goalAt(int x, int y, int z) {
        return goals.entrySet().stream().filter(entry -> entry.getValue().region().contains(x, y, z)).map(Map.Entry::getKey).findFirst();
    }

    public Optional<Region> cage(TeamColor team) {
        return Optional.ofNullable(cages.get(team));
    }

    public boolean inCage(int x, int y, int z) {
        return cages.values().stream().anyMatch(cage -> cage.contains(x, y, z));
    }

    public Optional<TeamColor> bedAt(int x, int y, int z) {
        return beds.entrySet().stream().filter(entry -> {
            Point bed = entry.getValue();
            return Math.abs(bed.blockX() - x) <= 1 && bed.blockY() == y && Math.abs(bed.blockZ() - z) <= 1;
        }).map(Map.Entry::getKey).findFirst();
    }
}

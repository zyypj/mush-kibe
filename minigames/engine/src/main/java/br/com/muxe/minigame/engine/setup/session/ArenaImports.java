package br.com.muxe.minigame.engine.setup.session;

import br.com.muxe.minigame.engine.arena.ArenaStore;
import br.com.muxe.minigame.engine.setup.ArenaDraft;
import br.com.muxe.minigame.engine.setup.ArenaFiles;
import br.com.muxe.minigame.engine.setup.SetupChecklist;
import br.com.muxe.minigame.engine.setup.SetupSchema;
import br.com.muxe.minigame.engine.setup.TeamRule;
import br.com.muxe.minigame.engine.world.anvil.AnvilImporter;
import br.com.muxe.minigame.engine.world.map.MapTemplate;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class ArenaImports {

    public static final String FILE = "arena.yml";

    private final SetupSchema schema;
    private final ArenaStore arenas;
    private final MapReader maps;

    public ArenaImports(SetupSchema schema, ArenaStore arenas) {
        this(schema, arenas, AnvilImporter::importWorld);
    }

    ArenaImports(SetupSchema schema, ArenaStore arenas, MapReader maps) {
        this.schema = schema;
        this.arenas = arenas;
        this.maps = maps;
    }

    public static List<Path> waiting(Path container, Set<String> loadedWorlds) throws IOException {
        if (!Files.isDirectory(container)) {
            return List.of();
        }
        try (Stream<Path> listing = Files.list(container)) {
            return listing
                .filter(folder -> Files.isRegularFile(folder.resolve(FILE)))
                .filter(folder -> !loadedWorlds.contains(folder.getFileName().toString()))
                .sorted()
                .toList();
        }
    }

    public Optional<String> run(Path folder) throws IOException {
        String name = folder.getFileName().toString();
        if (!ArenaDraft.isValidName(name)) {
            return Optional.of("the folder name is not a valid arena name");
        }
        if (!AnvilImporter.isWorldFolder(folder)) {
            return Optional.of("the folder has no region folder");
        }
        if (arenas.names().contains(name)) {
            return Optional.of("an arena with this name already exists");
        }
        Path file = folder.resolve(FILE);
        ArenaDraft draft = ArenaFiles.parse(name, Files.readString(file), file.toString()).draft();
        if (!schema.modes().contains(draft.mode())) {
            return Optional.of("unknown mode " + draft.mode());
        }
        TeamRule teams = schema.teams(draft.mode());
        if (!teams.isChosen()) {
            draft.restoreTeams(teams.fixed());
        }
        MapTemplate map = maps.read(folder);
        if (map.chunkCount() == 0) {
            return Optional.of("the map has no blocks");
        }
        schema.derive(draft, new MapBlocks(map));
        SetupChecklist checklist = SetupChecklist.of(schema, draft);
        if (!checklist.isReady()) {
            return Optional.of("it is missing " + missing(checklist));
        }
        arenas.save(draft, true, map);
        return Optional.empty();
    }

    private static String missing(SetupChecklist checklist) {
        String steps = checklist.missing().stream().map(item -> ArenaDraft.key(item.step(), item.team())).collect(Collectors.joining(", "));
        if (checklist.teamsDone()) {
            return steps;
        }
        String teams = "teams (" + checklist.teamCount() + " of " + checklist.teamRule().count() + ")";
        return steps.isEmpty() ? teams : teams + ", " + steps;
    }

    @FunctionalInterface
    interface MapReader {

        MapTemplate read(Path folder) throws IOException;
    }
}

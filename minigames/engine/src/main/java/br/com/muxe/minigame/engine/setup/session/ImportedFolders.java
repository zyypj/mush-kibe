package br.com.muxe.minigame.engine.setup.session;

import br.com.muxe.minigame.engine.arena.ArenaStore;
import br.com.muxe.minigame.engine.setup.ArenaDraft;
import br.com.muxe.minigame.engine.world.anvil.AnvilImporter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public final class ImportedFolders {

    private ImportedFolders() {
    }

    public static List<Path> leftovers(Path container, ArenaStore arenas, Set<String> loadedWorlds) throws IOException {
        if (!Files.isDirectory(container)) {
            return List.of();
        }
        List<Path> candidates;
        try (Stream<Path> listing = Files.list(container)) {
            candidates = listing.filter(Files::isDirectory).sorted().toList();
        }
        List<Path> leftovers = new ArrayList<>();
        for (Path folder : candidates) {
            if (imported(folder, arenas, loadedWorlds)) {
                leftovers.add(folder);
            }
        }
        return List.copyOf(leftovers);
    }

    public static boolean imported(Path folder, ArenaStore arenas, Set<String> loadedWorlds) throws IOException {
        String name = folder.getFileName().toString();
        return ArenaDraft.isValidName(name) && !loadedWorlds.contains(name) && AnvilImporter.isWorldFolder(folder)
            && arenas.map(name).filter(map -> map.chunkCount() > 0).isPresent();
    }

    public static void delete(Path folder) throws IOException {
        if (!Files.exists(folder)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(folder)) {
            for (Path path : walk.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(path);
            }
        }
    }
}

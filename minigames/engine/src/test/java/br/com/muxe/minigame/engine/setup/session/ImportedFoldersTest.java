package br.com.muxe.minigame.engine.setup.session;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.minigame.engine.arena.FileArenaStore;
import br.com.muxe.minigame.engine.setup.ArenaDraft;
import br.com.muxe.minigame.engine.world.map.MapFixtures;
import br.com.muxe.minigame.engine.world.map.MapTemplate;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ImportedFoldersTest {

    private final MapTemplate built = MapTemplate.builder().put(MapFixtures.chunk(0, 0, MapFixtures.section(4, 1, 0))).build();

    @TempDir
    Path server;

    @Test
    void onlyWorldFoldersWhoseArenaAlreadyHasItsMapAreLeftovers() throws IOException {
        FileArenaStore arenas = new FileArenaStore(server.resolve("plugins").resolve("game"));
        arenas.save(new ArenaDraft("solo_majestic", "solo", "Mapa"), true, built);
        arenas.save(new ArenaDraft("solo_vazio", "solo", "Mapa"), false, MapTemplate.empty());
        arenas.save(new ArenaDraft("solo_aberto", "solo", "Mapa"), true, built);
        worldFolder("solo_majestic");
        worldFolder("solo_vazio");
        worldFolder("solo_novo");
        worldFolder("solo_aberto");
        worldFolder("previa_aura");
        worldFolder("Lobby");
        Files.createDirectories(server.resolve("solo_sem_regiao"));

        assertThat(ImportedFolders.leftovers(server, arenas, Set.of("solo_aberto")))
            .extracting(path -> path.getFileName().toString())
            .containsExactly("solo_majestic");
    }

    @Test
    void deletingAFolderRemovesEverythingInsideAndAMissingFolderIsFine() throws IOException {
        Path folder = worldFolder("solo_majestic");
        Files.writeString(folder.resolve("region").resolve("r.0.0.mca"), "chunks");
        Files.writeString(folder.resolve("level.dat"), "level");

        ImportedFolders.delete(folder);
        ImportedFolders.delete(server.resolve("solo_inexistente"));

        assertThat(folder).doesNotExist();
        assertThat(server).exists();
    }

    @Test
    void aServerWithoutAWorldContainerHasNoLeftovers() throws IOException {
        assertThat(ImportedFolders.leftovers(server.resolve("missing"), new FileArenaStore(server), Set.of())).isEmpty();
    }

    private Path worldFolder(String name) throws IOException {
        Path folder = server.resolve(name);
        Files.createDirectories(folder.resolve("region"));
        return folder;
    }
}

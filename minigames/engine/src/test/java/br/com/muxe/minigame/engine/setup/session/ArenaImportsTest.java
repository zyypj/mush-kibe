package br.com.muxe.minigame.engine.setup.session;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.muxe.minigame.engine.arena.FileArenaStore;
import br.com.muxe.minigame.engine.setup.ArenaDraft;
import br.com.muxe.minigame.engine.setup.ArenaFiles.StoredArena;
import br.com.muxe.minigame.engine.setup.Point;
import br.com.muxe.minigame.engine.setup.SetupBlocks;
import br.com.muxe.minigame.engine.setup.SetupSchema;
import br.com.muxe.minigame.engine.setup.SetupStep;
import br.com.muxe.minigame.engine.setup.StepKind;
import br.com.muxe.minigame.engine.setup.TeamRule;
import br.com.muxe.minigame.engine.team.TeamColor;
import br.com.muxe.minigame.engine.world.map.MapFixtures;
import br.com.muxe.minigame.engine.world.map.MapTemplate;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ArenaImportsTest {

    private static final String COMPLETE = """
        mode: 1v1
        display-name: Bloom
        points:
          area-espera:
            pos1:
              - x: 8.0
                y: 106.0
                z: 8.0
            pos2:
              - x: 9.0
                y: 107.0
                z: 9.0
          spawn:
            azul:
              - x: 8.5
                y: 94.0
                z: -7.5
            vermelho:
              - x: 8.5
                y: 94.0
                z: 24.5
                yaw: 180.0
        numbers:
          void: 30.0
        """;

    private final MapTemplate built = MapTemplate.builder().put(MapFixtures.chunk(-1, 0, MapFixtures.section(4, 1, 0))).build();
    private final SetupSchema schema = new ImportSchema();

    @TempDir
    Path server;

    private FileArenaStore arenas;

    @BeforeEach
    void createStore() {
        arenas = new FileArenaStore(server.resolve("plugins").resolve("game"));
    }

    @Test
    void aWorldFolderWithACompleteArenaFileBecomesAReadyArena() throws IOException {
        Path folder = arenaFolder("bloom", COMPLETE);

        assertThat(imports(built).run(folder)).isEmpty();

        StoredArena stored = arenas.read("bloom").orElseThrow();
        assertThat(stored.ready()).isTrue();
        assertThat(stored.draft().mode()).isEqualTo("1v1");
        assertThat(stored.draft().displayName()).isEqualTo("Bloom");
        assertThat(stored.draft().teams()).containsExactly(TeamColor.AZUL, TeamColor.VERMELHO);
        assertThat(stored.draft().points("spawn.vermelho")).containsExactly(new Point(8.5, 94, 24.5, 180, 0));
        assertThat(arenas.map("bloom").orElseThrow().chunkCount()).isEqualTo(1);
    }

    @Test
    void theDerivedDataComesFromTheBlocksOfTheMap() throws IOException {
        assertThat(imports(built).run(arenaFolder("bloom", COMPLETE))).isEmpty();

        assertThat(arenas.read("bloom").orElseThrow().draft().allData()).containsEntry("inside", "true").containsEntry("above", "false").containsEntry("outside", "false");
    }

    @Test
    void anIncompleteArenaIsRefusedWithWhatIsMissing() throws IOException {
        Path folder = arenaFolder("bloom", COMPLETE.replace("vermelho:", "verde:").replace("void:", "outro:"));

        assertThat(imports(built).run(folder)).hasValue("it is missing void, spawn.vermelho");
        assertThat(arenas.names()).isEmpty();
    }

    @Test
    void aModeWithChosenTeamsNeedsAllOfThem() throws IOException {
        Path folder = arenaFolder("bloom", COMPLETE.replace("mode: 1v1", "mode: solo\nteams:\n  - azul"));

        assertThat(imports(built).run(folder)).hasValue("it is missing teams (1 of 8)");
    }

    @Test
    void anArenaThatAlreadyExistsIsNeverReplaced() throws IOException {
        arenas.save(new ArenaDraft("bloom", "solo", "Antiga"), false, MapTemplate.empty());

        assertThat(imports(built).run(arenaFolder("bloom", COMPLETE))).hasValue("an arena with this name already exists");
        assertThat(arenas.read("bloom").orElseThrow().draft().displayName()).isEqualTo("Antiga");
    }

    @Test
    void badFoldersModesAndMapsAreRefused() throws IOException {
        Path withoutRegion = Files.createDirectories(server.resolve("sem_regiao"));
        Files.writeString(withoutRegion.resolve(ArenaImports.FILE), COMPLETE);

        assertThat(imports(built).run(withoutRegion)).hasValue("the folder has no region folder");
        assertThat(imports(built).run(arenaFolder("Nome Ruim", COMPLETE))).hasValue("the folder name is not a valid arena name");
        assertThat(imports(built).run(arenaFolder("outro_modo", COMPLETE.replace("1v1", "9v9")))).hasValue("unknown mode 9v9");
        assertThat(imports(MapTemplate.empty()).run(arenaFolder("vazia", COMPLETE))).hasValue("the map has no blocks");
        assertThatThrownBy(() -> imports(built).run(arenaFolder("sem_modo", "display-name: X"))).isInstanceOf(IOException.class).hasMessageContaining("no mode");
        assertThat(arenas.names()).isEmpty();
    }

    @Test
    void onlyFoldersWithAnArenaFileAndNoLoadedWorldAreWaiting() throws IOException {
        arenaFolder("bloom", COMPLETE);
        arenaFolder("aberta", COMPLETE);
        Files.createDirectories(server.resolve("lobby").resolve("region"));

        assertThat(ArenaImports.waiting(server, Set.of("aberta"))).extracting(folder -> folder.getFileName().toString()).containsExactly("bloom");
        assertThat(ArenaImports.waiting(server.resolve("missing"), Set.of())).isEmpty();
    }

    private ArenaImports imports(MapTemplate map) {
        return new ArenaImports(schema, arenas, folder -> map);
    }

    private Path arenaFolder(String name, String definition) throws IOException {
        Path folder = server.resolve(name);
        Files.createDirectories(folder.resolve("region"));
        Files.writeString(folder.resolve(ArenaImports.FILE), definition);
        return folder;
    }

    private static final class ImportSchema implements SetupSchema {

        @Override
        public List<String> modes() {
            return List.of("solo", "1v1");
        }

        @Override
        public TeamRule teams(String mode) {
            return mode.equals("1v1") ? TeamRule.fixed(TeamColor.AZUL, TeamColor.VERMELHO) : TeamRule.chosen(8);
        }

        @Override
        public List<SetupStep> steps(String mode) {
            return List.of(
                new SetupStep("area-espera", "Área da espera", StepKind.REGION, false, 2, 2, List.of("&eÁREA {index}")),
                SetupStep.single("void", "Altura do void", StepKind.HEIGHT, false),
                SetupStep.single("spawn", "Spawn", StepKind.LOCATION, true, "&aSPAWN", "{team}")
            );
        }

        @Override
        public void derive(ArenaDraft draft, SetupBlocks blocks) {
            draft.putData("inside", String.valueOf(blocks.solid(-1, 64, 0)));
            draft.putData("above", String.valueOf(blocks.solid(-1, 80, 0)));
            draft.putData("outside", String.valueOf(blocks.solid(0, 64, 0)));
        }
    }
}

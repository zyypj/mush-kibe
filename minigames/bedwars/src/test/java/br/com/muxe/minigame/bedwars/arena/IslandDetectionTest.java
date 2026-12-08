package br.com.muxe.minigame.bedwars.arena;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.minigame.api.arena.ArenaSchema;
import br.com.muxe.minigame.bedwars.game.IslandShape;
import br.com.muxe.minigame.bedwars.settings.IslandRules;
import br.com.muxe.minigame.engine.mode.GameMode;
import br.com.muxe.minigame.engine.mode.GameModeLoader;
import br.com.muxe.minigame.engine.setup.ArenaDraft;
import br.com.muxe.minigame.engine.setup.Point;
import br.com.muxe.minigame.engine.setup.SetupBlocks;
import br.com.muxe.minigame.engine.team.TeamColor;
import java.io.File;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class IslandDetectionTest {

    private final ConfigurationSection modes = YamlConfiguration.loadConfiguration(new File("src/main/resources/config.yml")).getConfigurationSection("modes");
    private final List<GameMode> loaded = GameModeLoader.load(modes);
    private final ArenaSchema schema = BedWarsSchema.from(loaded, modes, IslandRules.DEFAULTS);

    @Test
    void savingTheSetupStoresTheIslandOfEachTeamSplitFromTheBridgeToTheMiddle() {
        ArenaDraft draft = arena();

        schema.derive(draft, solid(map()));
        Map<TeamColor, IslandShape> islands = IslandDetection.read(draft);

        assertThat(draft.allData()).containsOnlyKeys("island.vermelho", "island.azul");
        assertThat(islands.get(TeamColor.VERMELHO).minX()).isEqualTo(-25);
        assertThat(islands.get(TeamColor.VERMELHO).width()).isEqualTo(15);
        assertThat(islands.get(TeamColor.AZUL).minX()).isEqualTo(11);
        assertThat(islands.get(TeamColor.AZUL).width()).isEqualTo(15);
        assertThat(islands.get(TeamColor.AZUL).depth()).isEqualTo(11);
    }

    @Test
    void aTeamWithoutSpawnOrOverTheVoidLosesItsOldIsland() {
        ArenaDraft draft = arena();
        draft.putData("island.azul", IslandShape.circle(20, 20, 0, 3).encode());
        Set<String> onlyRed = map();
        onlyRed.removeIf(block -> Integer.parseInt(block.split(",")[0]) > 10);

        IslandDetection.derive(draft, solid(onlyRed), IslandRules.DEFAULTS);

        assertThat(draft.allData()).containsOnlyKeys("island.vermelho");
        assertThat(IslandDetection.read(draft)).containsOnlyKeys(TeamColor.VERMELHO);
    }

    private ArenaDraft arena() {
        ArenaDraft draft = ArenaDraft.create("1v1_teste", "1v1", schema);
        draft.set(BedWarsSchema.SPAWN, TeamColor.VERMELHO, new Point(-19.5, 20, 0.5, 0, 0));
        draft.set(BedWarsSchema.SPAWN, TeamColor.AZUL, new Point(20.5, 20, 0.5, 0, 0));
        draft.set(BedWarsSchema.DIAMOND, null, Point.block(0, 20, 0));
        return draft;
    }

    private static Set<String> map() {
        Set<String> blocks = new HashSet<>();
        for (int x = -25; x <= 25; x++) {
            for (int z = -5; z <= 5; z++) {
                if (Math.abs(x) >= 15 || z == 0 || Math.abs(x) <= 2) {
                    blocks.add(x + ",19," + z);
                }
            }
        }
        return blocks;
    }

    private static SetupBlocks solid(Set<String> blocks) {
        return (x, y, z) -> blocks.contains(x + "," + y + "," + z);
    }
}

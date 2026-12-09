package br.com.muxe.core.bukkit.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class ConfigMigrationTest {

    private static final ConfigMigration DUELS = new ConfigMigration("menus.statistics.games.duels.opens", "soon", "duels");

    @Test
    void aValueAnOlderVersionWroteIsReplacedByTheNewOne() throws InvalidConfigurationException {
        YamlConfiguration onDisk = yaml("menus:", "  statistics:", "    games:", "      duels:", "        opens: soon");

        assertThat(PluginConfig.migrate(onDisk, List.of(DUELS))).isEqualTo(1);
        assertThat(onDisk.getString("menus.statistics.games.duels.opens")).isEqualTo("duels");
    }

    @Test
    void aValueTheServerChangedOnPurposeIsKept() throws InvalidConfigurationException {
        YamlConfiguration onDisk = yaml("menus:", "  statistics:", "    games:", "      duels:", "        opens: nothing");

        assertThat(PluginConfig.migrate(onDisk, List.of(DUELS))).isZero();
        assertThat(onDisk.getString("menus.statistics.games.duels.opens")).isEqualTo("nothing");
    }

    @Test
    void aMissingPathIsNotCreated() throws InvalidConfigurationException {
        YamlConfiguration onDisk = yaml("menus:", "  other: 1");

        assertThat(DUELS.apply(onDisk)).isFalse();
        assertThat(onDisk.isSet("menus.statistics.games.duels.opens")).isFalse();
    }

    @Test
    void everyCoreMigrationEndsOnTheValueTheJarShips() throws Exception {
        YamlConfiguration jar = new YamlConfiguration();
        try (InputStreamReader reader = new InputStreamReader(getClass().getResourceAsStream("/config.yml"), StandardCharsets.UTF_8)) {
            jar.load(reader);
        }

        assertThat(CoreConfigMigrations.ALL).isNotEmpty()
            .allSatisfy(migration -> assertThat(jar.get(migration.path())).isEqualTo(migration.to()));
    }

    private static YamlConfiguration yaml(String... lines) throws InvalidConfigurationException {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.loadFromString(String.join("\n", lines));
        return yaml;
    }
}

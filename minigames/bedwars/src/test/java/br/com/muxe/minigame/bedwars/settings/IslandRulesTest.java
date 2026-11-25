package br.com.muxe.minigame.bedwars.settings;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.minigame.bedwars.game.IslandArea;
import java.io.File;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class IslandRulesTest {

    @Test
    void theConfigHasTheRecordedRegenerationAndAFallbackWhenTheSectionIsMissing() {
        IslandRules rules = IslandRules.from(YamlConfiguration.loadConfiguration(new File("src/main/resources/config.yml")).getConfigurationSection("island"));

        assertThat(rules.scanRadius()).isEqualTo(40);
        assertThat(rules.bounds()).isEqualTo(new IslandArea.Bounds(2, 12, 6));
        assertThat(rules.healPool().regenTicks()).isEqualTo(100);
        assertThat(rules.healPool().particles()).isEqualTo(25);
        assertThat(rules.healPool().particleEverySeconds()).isEqualTo(2);
        assertThat(IslandRules.from(null)).isEqualTo(IslandRules.DEFAULTS);
    }
}

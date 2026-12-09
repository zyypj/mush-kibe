package br.com.muxe.minigame.duels.lobby.npc;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.minigame.api.lobby.Spot;
import br.com.muxe.minigame.duels.DuelsPlugin;
import org.junit.jupiter.api.Test;

class StatsNpcSettingsTest {

    private static final LocalizedConfig TEXTS = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml");

    @Test
    void theStatisticsNpcStandsBesideTheMissionsNpc() {
        StatsNpcSettings settings = StatsNpcSettings.from(TEXTS.standard().getConfigurationSection("lobby.stats-npc"));

        assertThat(settings.spot()).isEqualTo(new Spot("lobby", 46.5, 62.0, 30.5, -146.25f));
        assertThat(settings.lines()).containsExactly("&b&lSUAS ESTATÍSTICAS", "&eClique para ver!");
    }

    @Test
    void theStatisticsNpcIsTranslated() {
        StatsNpcSettings english = StatsNpcSettings.from(TEXTS.in(Language.ENGLISH).getConfigurationSection("lobby.stats-npc"));

        assertThat(english.lines()).containsExactly("&b&lYOUR STATISTICS", "&eClick to view!");
        assertThat(english.spot().z()).isEqualTo(30.5);
    }
}

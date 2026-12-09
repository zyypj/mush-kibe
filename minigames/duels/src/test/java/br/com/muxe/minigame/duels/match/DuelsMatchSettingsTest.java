package br.com.muxe.minigame.duels.match;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.minigame.api.settings.MatchSettings;
import br.com.muxe.minigame.duels.DuelsPlugin;
import org.junit.jupiter.api.Test;

class DuelsMatchSettingsTest {

    private final LocalizedConfig texts = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml");

    @Test
    void theMatchSettingsOfDuelsLoadInEveryLanguage() {
        for (Language language : Language.values()) {
            MatchSettings settings = MatchSettings.from(texts.in(language));

            assertThat(settings.waitingHotbar().menu()).isEmpty();
            assertThat(settings.waitingHotbar().leave().slot()).isEqualTo(8);
            assertThat(settings.lobbyGroup()).isEqualTo("duels-lobby");
        }
    }
}

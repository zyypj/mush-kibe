package br.com.muxe.minigame.duels.lobby.mission;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.minigame.duels.DuelsPlugin;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MissionFilterSettingsTest {

    private static final LocalizedConfig TEXTS = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml");
    private static final MissionFilterSettings SETTINGS = MissionFilterSettings.from(TEXTS.standard().getConfigurationSection("missions.filter"));
    private static final Map<String, String> NAMES = Map.of("the_bridge", "The Bridge", "sumo", "Sumô");

    @Test
    void theButtonAndMenuFollowTheReference() {
        assertThat(SETTINGS.button().slot()).isEqualTo(36);
        assertThat(SETTINGS.title()).isEqualTo("Missões: Filtrar modos");
        assertThat(SETTINGS.add()).containsExactly(" ", "&eClique para adicionar.");
        assertThat(SETTINGS.remove()).containsExactly(" ", "&cClique para remover.");
        assertThat(SETTINGS.back().slot()).isEqualTo(40);
    }

    @Test
    void theButtonListsTheChosenModesOrSaysEveryMode() {
        assertThat(SETTINGS.selectedText(List.of("the_bridge"), NAMES::get)).isEqualTo("&aThe Bridge");
        assertThat(SETTINGS.selectedText(List.of("the_bridge", "sumo"), NAMES::get)).isEqualTo("&aThe Bridge&7, &aSumô");
        assertThat(SETTINGS.selectedText(List.of(), NAMES::get)).isEqualTo("&aTodos");
        MissionFilterSettings english = MissionFilterSettings.from(TEXTS.in(Language.ENGLISH).getConfigurationSection("missions.filter"));
        assertThat(english.selectedText(List.of(), NAMES::get)).isEqualTo("&aAll");
    }
}

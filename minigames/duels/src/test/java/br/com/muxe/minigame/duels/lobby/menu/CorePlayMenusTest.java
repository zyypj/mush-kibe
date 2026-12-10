package br.com.muxe.minigame.duels.lobby.menu;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.bukkit.play.PlayNetwork;
import br.com.muxe.core.bukkit.play.menu.PlayAction;
import br.com.muxe.core.bukkit.play.menu.PlayGame;
import br.com.muxe.core.bukkit.play.menu.PlaySettings;
import br.com.muxe.minigame.duels.DuelsPlugin;
import br.com.muxe.minigame.duels.bootstrap.DuelsLobby;
import br.com.muxe.minigame.duels.mode.DuelModes;
import br.com.muxe.minigame.duels.mode.FamilyRules;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class CorePlayMenusTest {

    private static final LocalizedConfig TEXTS = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml");
    private static final DuelModes MODES = DuelModes.from(TEXTS.standard());
    private static final PlayGame PLAY = PlaySettings.from(coreConfig().getConfigurationSection(PlayNetwork.SECTION)).game("duels").orElseThrow();

    @Test
    void everyPlayableModeIsInTheCoreMenuOfItsFamily() {
        Set<String> shown = new HashSet<>();
        PLAY.menus().forEach((menu, settings) -> settings.buttons().values().stream()
            .filter(button -> button.action() == PlayAction.PLAY)
            .forEach(button -> {
                assertThat(MODES.require(button.mode()).family()).as(button.mode()).isEqualTo(menu);
                shown.add(button.mode());
            }));

        assertThat(shown).containsExactlyInAnyOrderElementsOf(MODES.modes().stream().map(DuelModes.DuelMode::id).toList());
        assertThat(PLAY.modes().keySet()).containsAll(shown);
    }

    @Test
    void theKitEditorButtonsOpenTheEditorOfTheirOwnFamily() {
        for (FamilyRules family : MODES.families()) {
            PLAY.menu(family.id()).map(menu -> menu.buttons().get("edit")).ifPresent(edit -> {
                assertThat(edit.action()).isEqualTo(PlayAction.CUSTOM);
                assertThat(edit.id()).isEqualTo(DuelsLobby.EDIT_KIT_ACTION);
                assertThat(edit.value()).isEqualTo(family.id());
            });
        }
        assertThat(PLAY.menu(DuelsLobby.ALL_MENU)).isPresent();
        assertThat(PLAY.menu("the_bridge").orElseThrow().buttons()).containsKey("edit");
        assertThat(PLAY.menu("sumo").orElseThrow().buttons()).doesNotContainKey("edit");
    }

    private static YamlConfiguration coreConfig() {
        try {
            for (URL url : Collections.list(CorePlayMenusTest.class.getClassLoader().getResources("config.yml"))) {
                try (InputStreamReader reader = new InputStreamReader(url.openStream(), StandardCharsets.UTF_8)) {
                    YamlConfiguration config = YamlConfiguration.loadConfiguration(reader);
                    if (config.isConfigurationSection(PlayNetwork.SECTION + ".games.duels")) {
                        return config;
                    }
                }
            }
        } catch (IOException exception) {
            throw new IllegalStateException(exception);
        }
        throw new IllegalStateException("The core config with the play menus is not on the test classpath");
    }
}

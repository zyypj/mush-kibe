package br.com.muxe.minigame.api.settings;

import static org.assertj.core.api.Assertions.assertThat;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class SpectatorHotbarTest {

    @Test
    void aGameGivesSpectatorsOnlyTheItemsItConfigures() throws InvalidConfigurationException {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.loadFromString(String.join(System.lineSeparator(),
            "teleporter:",
            "  slot: 0",
            "  material: COMPASS",
            "play-again:",
            "  slot: 7",
            "  material: PAPER",
            "leave:",
            "  slot: 8",
            "  material: BED"
        ));

        SpectatorHotbar hotbar = SpectatorHotbar.from(yaml);

        assertThat(hotbar.spectator()).extracting(SpectatorHotbar.Entry::action)
            .containsExactly(SpectatorHotbar.Action.TELEPORTER, SpectatorHotbar.Action.PLAY_AGAIN, SpectatorHotbar.Action.LEAVE);
        assertThat(hotbar.winner()).extracting(SpectatorHotbar.Entry::action)
            .containsExactly(SpectatorHotbar.Action.PLAY_AGAIN, SpectatorHotbar.Action.LEAVE);
        assertThat(hotbar.action(3, "IRON_SWORD")).isEmpty();
        assertThat(hotbar.action(7, "PAPER")).contains(SpectatorHotbar.Action.PLAY_AGAIN);
    }
}

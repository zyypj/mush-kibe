package br.com.muxe.minigame.api.settings;

import static org.assertj.core.api.Assertions.assertThat;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class WaitingHotbarTest {

    @Test
    void aWaitingRoomWithoutAMenuItemOnlyGivesTheLeaveItem() throws InvalidConfigurationException {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.loadFromString(String.join(System.lineSeparator(),
            "leave:",
            "  slot: 8",
            "  material: BED",
            "  name: \"&aVoltar ao Lobby\""
        ));

        WaitingHotbar hotbar = WaitingHotbar.from(yaml);

        assertThat(hotbar.menu()).isEmpty();
        assertThat(hotbar.items()).extracting(HotbarItem::material).containsExactly("BED");
        assertThat(hotbar.opensMenu(8)).isFalse();
    }

    @Test
    void theMenuItemOpensTheMenuFromItsSlot() throws InvalidConfigurationException {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.loadFromString(String.join(System.lineSeparator(),
            "menu:",
            "  slot: 4",
            "  material: EMERALD",
            "leave:",
            "  slot: 8",
            "  material: BED"
        ));

        WaitingHotbar hotbar = WaitingHotbar.from(yaml);

        assertThat(hotbar.items()).extracting(HotbarItem::slot).containsExactly(4, 8);
        assertThat(hotbar.opensMenu(4)).isTrue();
        assertThat(hotbar.opensMenu(8)).isFalse();
    }
}

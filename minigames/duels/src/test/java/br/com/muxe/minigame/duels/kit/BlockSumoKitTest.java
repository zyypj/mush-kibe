package br.com.muxe.minigame.duels.kit;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.minigame.duels.DuelsPlugin;
import java.util.List;
import java.util.Map;
import org.bukkit.configuration.ConfigurationSection;
import org.junit.jupiter.api.Test;

class BlockSumoKitTest {

    private final ConfigurationSection section = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml").standard().getConfigurationSection("kits.block_sumo");

    @Test
    void theArmourIsUnbreakableTeamLeatherWithoutAHelmet() {
        List<Map<?, ?>> armor = section.getMapList("armor");

        assertThat(armor.stream().<Object>map(piece -> piece.get("material")).toList()).containsExactly("LEATHER_CHESTPLATE", "LEATHER_LEGGINGS", "LEATHER_BOOTS");
        assertThat(armor).allMatch(piece -> Boolean.TRUE.equals(piece.get("unbreakable")) && Boolean.TRUE.equals(piece.get("team-color")));
    }

    @Test
    void theShearsNeverBreakAndTheWoolHasTheColourOfTheTeam() {
        assertThat(section.getConfigurationSection("items").getKeys(false)).containsExactly("36", "37");
        assertThat(section.getString("items.36.material")).isEqualTo("SHEARS");
        assertThat(section.getBoolean("items.36.unbreakable")).isTrue();
        assertThat(section.getInt("items.37.amount")).isEqualTo(64);
        assertThat(section.getBoolean("items.37.team-color")).isTrue();
    }
}

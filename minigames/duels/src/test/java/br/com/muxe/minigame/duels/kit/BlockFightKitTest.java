package br.com.muxe.minigame.duels.kit;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.minigame.duels.DuelsPlugin;
import java.util.List;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.junit.jupiter.api.Test;

class BlockFightKitTest {

    private final ConfigurationSection section = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml").standard().getConfigurationSection("kits.block_fight");

    @Test
    void theArmourIsTeamLeatherOnTopAndIronBelowAllUnbreakableWithProtectionFour() {
        List<Map<?, ?>> armor = section.getMapList("armor");

        assertThat(armor.stream().<Object>map(piece -> piece.get("material")).toList()).containsExactly("LEATHER_HELMET", "LEATHER_CHESTPLATE", "IRON_LEGGINGS", "IRON_BOOTS");
        assertThat(armor.stream().<Object>map(piece -> piece.get("team-color")).toList()).containsExactly(true, true, null, null);
        assertThat(armor).allMatch(piece -> Boolean.TRUE.equals(piece.get("unbreakable")))
            .allMatch(piece -> Map.of("PROTECTION_ENVIRONMENTAL", 4).equals(piece.get("enchantments")));
    }

    @Test
    void theToolsAreUnbreakableAndTheBlocksKeepTheRecordedAmounts() {
        for (String slot : List.of("36", "42", "43", "44")) {
            assertThat(section.getBoolean("items." + slot + ".unbreakable")).isTrue();
        }
        assertThat(section.getInt("items.36.enchantments.DAMAGE_ALL")).isEqualTo(1);
        assertThat(section.getInt("items.42.enchantments.DIG_SPEED")).isEqualTo(1);
        assertThat(section.getInt("items.43.enchantments.DIG_SPEED")).isEqualTo(1);
        assertThat(Material.valueOf(section.getString("items.37.material"))).isEqualTo(Material.WOOL);
        assertThat(List.of(section.getInt("items.37.amount"), section.getInt("items.38.amount"), section.getInt("items.39.amount"), section.getInt("items.40.amount")))
            .containsExactly(64, 64, 16, 12);
    }
}

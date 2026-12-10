package br.com.muxe.minigame.duels.kit;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.minigame.duels.DuelsPlugin;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.junit.jupiter.api.Test;

class BridgeKitTest {

    private final ConfigurationSection config = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml").standard();

    @Test
    void theBridgeWearsAStainedGlassHelmetInTheTeamColourAndShowsItsUnbreakableToolsAndEfficiencyPickaxe() {
        ConfigurationSection section = config.getConfigurationSection("kits.the_bridge");
        assertThat(section.getInt("items.44.enchantments.DIG_SPEED")).isEqualTo(2);
        section.set("items.44.enchantments", null);
        Kit kit = Kit.from("the_bridge", section);
        List<KitItem> armor = kit.armor();

        assertThat(armor.getFirst().item().material()).isEqualTo(Material.STAINED_GLASS);
        assertThat(armor.getFirst().teamColored()).isTrue();
        assertThat(armor).extracting(piece -> piece.armorPiece().orElseThrow())
            .containsExactly(ArmorPiece.HELMET, ArmorPiece.CHESTPLATE, ArmorPiece.LEGGINGS, ArmorPiece.BOOTS);
        assertThat(kit.items().get(36).item().isUnbreakable()).isTrue();
        assertThat(kit.items().get(37).item().isUnbreakable()).isTrue();
        assertThat(kit.items().get(44).item().isUnbreakable()).isTrue();
        assertThat(List.of(kit.items().get(36), kit.items().get(37), kit.items().get(44), armor.get(1), armor.get(2), armor.get(3)))
            .allMatch(item -> !item.item().hidesFlags());
    }

    @Test
    void anArmorSlotIsReadFromTheConfigOrTheMaterial() {
        assertThat(ArmorPiece.find(" Helmet ")).contains(ArmorPiece.HELMET);
        assertThat(ArmorPiece.find("")).isEmpty();
        assertThat(ArmorPiece.ofMaterial("IRON_LEGGINGS")).contains(ArmorPiece.LEGGINGS);
        assertThat(ArmorPiece.ofMaterial("STAINED_GLASS")).isEmpty();
    }
}

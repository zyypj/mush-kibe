package br.com.muxe.minigame.duels.kit;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.minigame.duels.DuelsPlugin;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.junit.jupiter.api.Test;

class PearlFightKitTest {

    private final ConfigurationSection section = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml").standard().getConfigurationSection("kits.pearl_fight");

    @Test
    void theRecordedKitHasUnbreakableTeamLeatherAStickPearlsWoolAndShears() {
        assertThat(section.getInt("items.36.enchantments.KNOCKBACK")).isEqualTo(1);
        section.set("items.36.enchantments", null);
        Kit kit = Kit.from("pearl_fight", section);

        assertThat(kit.armor()).extracting(piece -> piece.item().material())
            .containsExactly(Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE, Material.LEATHER_LEGGINGS, Material.LEATHER_BOOTS);
        assertThat(kit.armor()).allMatch(KitItem::teamColored).allMatch(piece -> piece.item().isUnbreakable() && !piece.item().hidesFlags());
        assertThat(kit.items()).containsOnlyKeys(36, 37, 38, 39);
        assertThat(kit.items().get(36).item().material()).isEqualTo(Material.STICK);
        assertThat(section.getInt("items.37.amount")).isEqualTo(8);
        assertThat(section.getInt("items.38.amount")).isEqualTo(16);
        assertThat(kit.items().get(38).teamColored()).isTrue();
        assertThat(kit.items().get(39).item().material()).isEqualTo(Material.SHEARS);
        assertThat(kit.items().get(39).item().isUnbreakable()).isTrue();
    }
}

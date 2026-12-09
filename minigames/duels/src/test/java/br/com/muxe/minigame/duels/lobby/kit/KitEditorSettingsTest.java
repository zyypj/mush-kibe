package br.com.muxe.minigame.duels.lobby.kit;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.minigame.duels.DuelsPlugin;
import br.com.muxe.minigame.duels.kit.Kit;
import java.util.Set;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.junit.jupiter.api.Test;

class KitEditorSettingsTest {

    private static final LocalizedConfig TEXTS = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml");
    private static final KitEditorSettings SETTINGS = KitEditorSettings.from(TEXTS.standard().getConfigurationSection("lobby.kit-editor"));

    @Test
    void theListFollowsTheReference() {
        assertThat(SETTINGS.title()).isEqualTo("Editar inventários (1/1)");
        assertThat(SETTINGS.kits().keySet()).startsWith("gladiator", "gladiator_hg", "no_debuff");
        assertThat(SETTINGS.kit("the_bridge").orElseThrow().slot()).isEqualTo(16);
        assertThat(SETTINGS.kit("block_sumo").orElseThrow().slot()).isEqualTo(28);
        assertThat(SETTINGS.kitName("gladiator_hg")).isEqualTo("Gladiator HG");
        assertThat(SETTINGS.back().slot()).isEqualTo(48);
    }

    @Test
    void everyListedKitExistsInTheKitsSection() {
        Set<String> kits = TEXTS.standard().getConfigurationSection("kits").getKeys(false);

        assertThat(kits).containsAll(SETTINGS.kits().keySet());
    }

    @Test
    void theEditorHasResetBackAndSaveUnderTheGlassRow() {
        KitEditorSettings.Editor editor = SETTINGS.editor();

        assertThat(editor.title()).isEqualTo("Editar: {kit}");
        assertThat(editor.separator().material()).isEqualTo(Material.STAINED_GLASS_PANE);
        assertThat(editor.reset().slot()).isEqualTo(48);
        assertThat(editor.back().slot()).isEqualTo(49);
        assertThat(editor.save().slot()).isEqualTo(50);
        assertThat(editor.back().item().lore()).containsExactly("§7Para {menu}");
    }

    @Test
    void theEditorIsTranslated() {
        KitEditorSettings english = KitEditorSettings.from(TEXTS.in(Language.ENGLISH).getConfigurationSection("lobby.kit-editor"));

        assertThat(english.title()).isEqualTo("Edit Inventories (1/1)");
        assertThat(english.kitName("block_sumo")).isEqualTo("Block Sumo");
        assertThat(english.editor().save().item().name()).isEqualTo("§aSave Inventory");
    }

    @Test
    void theHgSimulatorKitCanBeEditedFromTheDuelsLobby() {
        ConfigurationSection items = TEXTS.standard().getConfigurationSection("kits.hg_simulator.items");

        assertThat(SETTINGS.kit("hg_simulator").orElseThrow().slot()).isEqualTo(21);
        assertThat(SETTINGS.kit("hg_simulator").orElseThrow().icon().material()).isEqualTo(Material.COBBLE_WALL);
        assertThat(items.getKeys(false)).hasSize(22).allSatisfy(slot -> assertThat(Kit.editable(Integer.parseInt(slot))).isTrue());
        assertThat(items.getString("0.material")).isEqualTo("IRON_HELMET");
        assertThat(items.getString("36.material")).isEqualTo("DIAMOND_SWORD");
        assertThat(items.getInt("36.enchantments.DAMAGE_ALL")).isEqualTo(1);
        assertThat(items.getInt("39.amount")).isEqualTo(2);
        assertThat(items.getString("44.material")).isEqualTo("WATER_BUCKET");
    }
}

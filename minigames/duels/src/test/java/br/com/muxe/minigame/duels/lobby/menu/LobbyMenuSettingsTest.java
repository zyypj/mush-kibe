package br.com.muxe.minigame.duels.lobby.menu;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.minigame.duels.DuelsPlugin;
import br.com.muxe.minigame.duels.mode.DuelModes;
import java.util.HashSet;
import java.util.OptionalInt;
import java.util.Set;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

class LobbyMenuSettingsTest {

    private static final LocalizedConfig TEXTS = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml");
    private static final LobbyMenuSettings MENUS = LobbyMenuSettings.from(TEXTS.standard().getConfigurationSection("lobby.menus"));
    private static final DuelModes MODES = DuelModes.from(TEXTS.standard());

    @Test
    void theBridgeMenuFollowsTheExport() {
        LobbyMenuSettings.FamilyMenu bridge = MENUS.family("the_bridge").orElseThrow();

        assertThat(bridge.title()).isEqualTo("Jogar The Bridge");
        assertThat(bridge.rows()).isEqualTo(4);
        assertThat(bridge.modes()).containsOnlyKeys("the_bridge", "the_bridge_2v2", "the_bridge_3v3", "the_bridge_4v4", "the_bridge_1v1v1v1");
        assertThat(bridge.modes().values()).extracting(LobbyMenuSettings.ModeSlot::slot).containsExactly(9, 11, 13, 15, 17);
        assertThat(bridge.modes().get("the_bridge_1v1v1v1").mapSlot()).isEqualTo(OptionalInt.of(26));
        assertThat(bridge.modes().get("the_bridge_3v3").item().amount()).isEqualTo(3);
        assertThat(bridge.modes().get("the_bridge").item().material()).isEqualTo(Material.STAINED_CLAY);
        assertThat(bridge.editSlot()).isEqualTo(OptionalInt.of(35));
        assertThat(bridge.backSlot()).isEqualTo(31);
    }

    @Test
    void modesWithoutAKitHaveNoEditButtonAndGladiatorHasNoMapSelector() {
        assertThat(MENUS.family("sumo").orElseThrow().editSlot()).isEmpty();
        assertThat(MENUS.family("boxing").orElseThrow().editSlot()).isEmpty();
        assertThat(MENUS.family("lava").orElseThrow().editSlot()).isEmpty();
        assertThat(MENUS.family("gladiator").orElseThrow().modes().values()).allMatch(slot -> slot.mapSlot().isEmpty());
        assertThat(MENUS.family("gladiator").orElseThrow().backSlot()).isEqualTo(22);
        assertThat(MENUS.family("sky_wars").orElseThrow().name()).contains("&a{variant}");
    }

    @Test
    void everyPlayableModeIsInAFamilyMenuOfItsOwnFamily() {
        Set<String> shown = new HashSet<>();
        MENUS.families().forEach((family, menu) -> menu.modes().keySet().forEach(mode -> {
            assertThat(MODES.require(mode).family()).as(mode).isEqualTo(family);
            shown.add(mode);
        }));

        assertThat(shown).containsExactlyInAnyOrderElementsOf(MODES.modes().stream().map(DuelModes.DuelMode::id).toList());
    }

    @Test
    void theAllModesMenuSendsEachEntryToTheRightPlace() {
        LobbyMenuSettings.All all = MENUS.all();

        assertThat(all.title()).isEqualTo("Duels: Todos os modos");
        assertThat(all.entries()).hasSize(20);
        assertThat(all.entries().get("sopa").action()).isEqualTo(LobbyMenuSettings.Action.SOON);
        assertThat(all.entries().get("hg_simulator").action()).isEqualTo(LobbyMenuSettings.Action.SOON);
        assertThat(all.entries().get("bed_wars").action()).isEqualTo(LobbyMenuSettings.Action.GAME);
        assertThat(all.entries().get("bed_wars").group()).isEqualTo("bedwars");
        assertThat(all.entries().get("sky_wars").action()).isEqualTo(LobbyMenuSettings.Action.SEPARATE);
        assertThat(all.entries().get("block_sumo").slot()).isEqualTo(33);
        all.entries().forEach((id, entry) -> {
            if (entry.action() == LobbyMenuSettings.Action.FAMILY || entry.action() == LobbyMenuSettings.Action.SEPARATE) {
                assertThat(MENUS.family(id)).as(id).isPresent();
            }
        });
    }

    @Test
    void theMenusAreTranslated() {
        LobbyMenuSettings english = LobbyMenuSettings.from(TEXTS.in(Language.ENGLISH).getConfigurationSection("lobby.menus"));

        assertThat(english.family("the_bridge").orElseThrow().title()).isEqualTo("Play The Bridge");
        assertThat(english.all().entries().get("sopa").item().name()).isEqualTo("§aSoup");
        assertThat(english.modeLore()).contains("&eClick to join.");
        assertThat(english.family("the_bridge").orElseThrow().modes()).isEqualTo(MENUS.family("the_bridge").orElseThrow().modes());
    }
}

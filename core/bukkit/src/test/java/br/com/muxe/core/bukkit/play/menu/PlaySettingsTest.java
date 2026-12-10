package br.com.muxe.core.bukkit.play.menu;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.language.domain.Language;
import java.time.Duration;
import java.util.OptionalInt;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

class PlaySettingsTest {

    private static final LocalizedConfig TEXTS = LocalizedConfig.bundled(PlaySettingsTest.class, "config.yml");
    private static final String SECTION = "play";
    private static final PlaySettings SETTINGS = PlaySettings.from(TEXTS.standard().getConfigurationSection(SECTION));

    @Test
    void theBridgeMenuKeepsItsSlotsMapsAndKitEditor() {
        PlayGame duels = SETTINGS.game("duels").orElseThrow();
        PlayMenu bridge = duels.menu("the_bridge").orElseThrow();

        assertThat(bridge.title()).isEqualTo("Jogar The Bridge");
        assertThat(bridge.rows()).isEqualTo(4);
        assertThat(bridge.backSlot()).isEqualTo(OptionalInt.of(31));
        assertThat(bridge.buttons().values().stream().filter(button -> button.action() == PlayAction.PLAY))
            .extracting(PlayButton::slot).containsExactly(9, 11, 13, 15, 17);
        assertThat(bridge.buttons().get("the_bridge_1v1v1v1-map").slot()).isEqualTo(26);
        assertThat(bridge.buttons().get("the_bridge_1v1v1v1-map").item().material()).isEqualTo(Material.PAPER);
        assertThat(bridge.buttons().get("the_bridge_1v1v1v1-map").item().name()).isEqualTo("§aSelecionar mapa ({variant})");
        assertThat(bridge.buttons().get("the_bridge_3v3").item().amount()).isEqualTo(3);
        assertThat(bridge.buttons().get("the_bridge").item().name()).isEqualTo("§a{mode}");
        assertThat(bridge.buttons().get("edit").action()).isEqualTo(PlayAction.CUSTOM);
        assertThat(bridge.buttons().get("edit").id()).isEqualTo("edit-kit");
        assertThat(bridge.buttons().get("edit").value()).isEqualTo("the_bridge");
        assertThat(bridge.buttons().get("edit").slot()).isEqualTo(35);
        assertThat(duels.modesOf("the_bridge")).containsExactly("the_bridge", "the_bridge_2v2", "the_bridge_3v3", "the_bridge_4v4", "the_bridge_1v1v1v1");
        assertThat(duels.variant("the_bridge_1v1v1v1")).isEqualTo("1v1v1v1");
        assertThat(duels.topKeyOf("sumo")).isEqualTo("modo:sumo");
    }

    @Test
    void familiesWithoutAKitOrMapChoiceLeaveThoseButtonsOut() {
        PlayGame duels = SETTINGS.game("duels").orElseThrow();

        assertThat(duels.menu("sumo").orElseThrow().buttons()).doesNotContainKey("edit");
        assertThat(duels.menu("gladiator").orElseThrow().buttons().values()).noneMatch(button -> button.action() == PlayAction.MAPS);
        assertThat(duels.menu("gladiator").orElseThrow().backSlot()).isEqualTo(OptionalInt.of(22));
        assertThat(duels.menu("sky_wars").orElseThrow().buttons().get("sky_wars").item().name()).isEqualTo("§a{variant}");
    }

    @Test
    void theAllModesMenuSendsEachEntryToTheRightPlace() {
        PlayGame duels = SETTINGS.game("duels").orElseThrow();
        PlayMenu all = duels.menu("all").orElseThrow();

        assertThat(all.title()).isEqualTo("Duels: Todos os modos");
        assertThat(all.buttons()).hasSize(20);
        assertThat(all.buttons().get("sopa").action()).isEqualTo(PlayAction.SOON);
        assertThat(all.buttons().get("bed_wars").action()).isEqualTo(PlayAction.GAME);
        assertThat(all.buttons().get("bed_wars").group()).isEqualTo("bedwars");
        assertThat(all.buttons().get("sky_wars").menu()).isEqualTo("sky_wars");
        assertThat(all.buttons().get("the_bridge").top()).isEqualTo("the_bridge");
        assertThat(all.buttons().get("block_sumo").slot()).isEqualTo(33);
        assertThat(all.buttons().values()).allMatch(PlayButton::amountPlayers);
        all.buttons().values().stream().filter(button -> button.action() == PlayAction.MENU)
            .forEach(button -> assertThat(duels.menu(button.menu())).as(button.menu()).isPresent());
    }

    @Test
    void bedWarsHasAModeMenuOpenedFromItsDuelsMenuAndFavouriteMaps() {
        PlayGame bedwars = SETTINGS.game("bedwars").orElseThrow();
        PlayMenu mode = bedwars.menu("mode").orElseThrow();
        PlayMenu duels = bedwars.menu("duels").orElseThrow();

        assertThat(mode.title()).isEqualTo("Bed Wars {mode}");
        assertThat(mode.buttons().values()).extracting(PlayButton::action).containsExactly(PlayAction.PLAY, PlayAction.MAPS, PlayAction.SOON);
        assertThat(duels.buttons()).containsOnlyKeys("1v1", "2v2", "3v3", "4v4", "4s");
        assertThat(duels.buttons().get("3v3").menu()).isEqualTo("mode");
        assertThat(duels.buttons().get("3v3").mode()).isEqualTo("3v3");
        assertThat(duels.buttons().get("3v3").item().amount()).isEqualTo(3);
        assertThat(bedwars.maps().favourites()).isTrue();
        assertThat(bedwars.maps().random()).isPresent();
        assertThat(bedwars.maps().search()).isPresent();
        assertThat(bedwars.top().empty()).contains("&7 Ninguém ainda.");
        assertThat(bedwars.mapPermission()).isEqualTo("muxe.bedwars.map-select");
        assertThat(SETTINGS.game("duels").orElseThrow().maps().favourites()).isFalse();
        assertThat(SETTINGS.topRefresh()).isEqualTo(Duration.ofSeconds(60));
    }

    @Test
    void theMenusAreTranslatedAndKeepTheirLayout() {
        PlaySettings english = PlaySettings.from(TEXTS.in(Language.ENGLISH).getConfigurationSection(SECTION));
        PlayGame duels = english.game("duels").orElseThrow();

        assertThat(duels.menu("the_bridge").orElseThrow().title()).isEqualTo("Play The Bridge");
        assertThat(duels.menu("all").orElseThrow().buttons().get("sopa").item().name()).isEqualTo("§aSoup");
        assertThat(duels.back().lore()).containsExactly("§7To {back}");
        assertThat(duels.menu("the_bridge").orElseThrow().buttons().keySet())
            .isEqualTo(SETTINGS.game("duels").orElseThrow().menu("the_bridge").orElseThrow().buttons().keySet());
        assertThat(english.game("bedwars").orElseThrow().menu("mode").orElseThrow().buttons().get("play").slot()).isEqualTo(11);
    }

    @Test
    void aServerWithoutThePlaySectionHasNoMenus() {
        assertThat(PlaySettings.from(null).games()).isEmpty();
        assertThat(PlaySettings.from(null).game("duels")).isEmpty();
    }
}

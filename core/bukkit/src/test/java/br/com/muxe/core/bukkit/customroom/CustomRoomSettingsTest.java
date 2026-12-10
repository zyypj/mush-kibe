package br.com.muxe.core.bukkit.customroom;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.combat.knockback.KnockbackProfiles;
import br.com.muxe.core.bukkit.config.DefaultedSections;
import br.com.muxe.core.bukkit.shop.ShopFixtures;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class CustomRoomSettingsTest {

    @Test
    void aServerFileWithoutTheCustomRoomStillShowsEveryGameAndMode() {
        YamlConfiguration server = serverFileWithoutNewSections();
        server.getConfigurationSection("custom-room");

        CustomRoomSettings settings = CustomRoomSettings.from(DefaultedSections.of(server, "custom-room"));

        assertThat(settings.section("selector.games").getKeys(false)).hasSize(12).contains("bedwars", "duels", "spleef");
        assertThat(settings.section("mode-menus.bedwars.modes").getKeys(false)).contains("solo", "duplas", "4s", "mega");
        assertThat(settings.item("room-menu.create").name()).isEqualTo("§aCriar sala");
        assertThat(settings.slot("room-menu.create")).isEqualTo(31);
    }

    @Test
    void theTemporaryModesOpenTheirOwnMenuWithPilaresAndComeBackToBedWars() {
        CustomRoomSettings settings = CustomRoomSettings.from(DefaultedSections.of(serverFileWithoutNewSections(), "custom-room"));

        assertThat(settings.section("mode-menus.bedwars.modes.temporary").getString("menu")).isEqualTo("bedwars-temporary");
        assertThat(settings.section("mode-menus.bedwars-temporary").getString("title")).isEqualTo("Selecionar modo (Modos temporários)");
        assertThat(settings.section("mode-menus.bedwars-temporary").getString("parent")).isEqualTo("bedwars");
        assertThat(settings.section("mode-menus.bedwars-temporary.modes").getKeys(false)).hasSize(13).contains("boost-solo", "classico-quartetos", "pilares");
        assertThat(settings.item("mode-menus.bedwars-temporary.modes.pilares").material()).isEqualTo(Material.BEDROCK);
        assertThat(settings.item("mode-menus.bedwars-temporary.modes.pilares").name()).isEqualTo("§aBed Wars Pilares");
        assertThat(settings.slot("mode-menus.bedwars-temporary.modes.pilares")).isEqualTo(24);
        assertThat(settings.section("mode-menus.bedwars-temporary.modes.classico-quartetos").getInt("amount")).isEqualTo(4);
    }

    @Test
    void eachDuelsFamilyOpensItsOwnModesAndComesBackToDuels() {
        CustomRoomSettings settings = CustomRoomSettings.from(DefaultedSections.of(serverFileWithoutNewSections(), "custom-room"));

        assertThat(settings.section("mode-menus.duels.modes.sumo").getString("menu")).isEqualTo("duels-sumo");
        assertThat(settings.section("mode-menus.duels-sumo").getString("title")).isEqualTo("Selecionar modo (Sumô)");
        assertThat(settings.section("mode-menus.duels-sumo").getString("parent")).isEqualTo("duels");
        assertThat(settings.section("mode-menus.duels-sumo").getString("game")).isEqualTo("duels");
        assertThat(settings.section("mode-menus.duels-sumo").getInt("back-slot")).isEqualTo(21);
        assertThat(settings.section("mode-menus.duels-sumo.modes").getKeys(false)).containsExactly("sumo");
        assertThat(settings.item("mode-menus.duels-sumo.modes.sumo").material()).isEqualTo(Material.STICK);
        assertThat(settings.item("mode-menus.duels-sumo.modes.sumo").name()).isEqualTo("§aSumô 1v1");
        assertThat(settings.slot("mode-menus.duels-sumo.modes.sumo")).isEqualTo(10);
        assertThat(settings.section("mode-menus.duels-the-bridge.modes").getKeys(false))
            .containsExactly("the_bridge", "the_bridge_2v2", "the_bridge_3v3", "the_bridge_4v4", "the_bridge_1v1v1v1");
        assertThat(settings.item("mode-menus.duels-the-bridge.modes.the_bridge").amount()).isEqualTo(1);
        assertThat(settings.item("mode-menus.duels-the-bridge.modes.the_bridge_4v4").amount()).isEqualTo(4);
        assertThat(settings.item("mode-menus.duels-the-bridge.modes.the_bridge_4v4").data()).isEqualTo((short) 11);
        assertThat(settings.item("mode-menus.duels-the-bridge.modes.the_bridge_1v1v1v1").data()).isEqualTo((short) 14);
        for (String family : settings.section("mode-menus.duels.modes").getKeys(false)) {
            String submenu = settings.section("mode-menus.duels.modes." + family).getString("menu");
            assertThat(settings.section("mode-menus." + submenu + ".modes").getKeys(false)).as(family).contains(family);
        }
    }

    @Test
    void aServerFileWithoutTheKnockbackStillHasTheProfiles() {
        YamlConfiguration server = serverFileWithoutNewSections();

        KnockbackProfiles profiles = KnockbackProfiles.from(DefaultedSections.of(server, "knockback"));

        assertThat(profiles.named("bedwars")).isPresent();
        assertThat(profiles.named("duels-combo")).isPresent();
    }

    private static YamlConfiguration serverFileWithoutNewSections() {
        YamlConfiguration server = new YamlConfiguration();
        server.set("hotbar.server-kinds", List.of("LOBBY"));
        server.setDefaults(ShopFixtures.CONFIG);
        return server;
    }
}

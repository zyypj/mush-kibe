package br.com.muxe.core.bukkit.menu.button;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class GameMenusTest {

    @Test
    void aButtonOpensTheMenuOfItsGameWhenTheGameOnThisServerKnowsIt() {
        List<String> opened = new ArrayList<>();
        GameMenus menus = new GameMenus();
        menus.provide("Duels", (player, menu) -> menu.equals("the_bridge") && opened.add(menu));

        assertThat(menus.open(null, "duels", "the_bridge")).isTrue();
        assertThat(menus.open(null, "duels", "lava")).isFalse();
        assertThat(menus.open(null, "duels", "")).isFalse();
        assertThat(menus.open(null, "bedwars", "the_bridge")).isFalse();
        assertThat(opened).containsExactly("the_bridge");

        menus.clear("duels");

        assertThat(menus.open(null, "duels", "the_bridge")).isFalse();
    }

    @Test
    void aGameButtonReadsTheMenuItOpens() {
        YamlConfiguration button = new YamlConfiguration();
        button.set("game", "Duels");
        button.set("menu", "the_bridge");

        assertThat(ButtonAction.from(button)).isEqualTo(new ButtonAction(ButtonAction.Type.GAME, "duels", "the_bridge"));
        assertThat(ButtonAction.game("bedwars").menu()).isEmpty();
    }
}

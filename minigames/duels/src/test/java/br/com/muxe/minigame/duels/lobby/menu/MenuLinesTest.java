package br.com.muxe.minigame.duels.lobby.menu;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.minigame.api.lobby.top.TopEntry;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class MenuLinesTest {

    private static final LobbyMenuSettings.TopLines TOP = new LobbyMenuSettings.TopLines(
        List.of("&a 1º &7{name}: &e{value}", "&e 2º &7{name}: &e{value}", "&c 3º &7{name}: &e{value}"), "...");

    @Test
    void theDailyTopFillsTheMissingPositionsWithNobody() {
        TopEntry first = new TopEntry(1, UUID.randomUUID(), "shinyruins", 6, 6);

        assertThat(MenuLines.top(TOP, List.of(first), id -> "&7")).containsExactly("&a 1º &7&7shinyruins: &e6", "&e 2º &7...: &e0", "&c 3º &7...: &e0");
    }

    @Test
    void theLoreCountsPlayersAndExpandsTheTop() {
        List<String> lore = MenuLines.expand(List.of("&7{players} jogando agora!", " ", "{top}", "&eClique para entrar."), List.of("a", "b"), 1290);

        assertThat(lore).containsExactly("&71.290 jogando agora!", " ", "a", "b", "&eClique para entrar.");
    }

    @Test
    void aVariantIsTheModeNameWithoutItsFamily() {
        assertThat(MenuLines.variant("The Bridge 1v1v1v1", "The Bridge")).isEqualTo("1v1v1v1");
        assertThat(MenuLines.variant("UHC Build 1v1", "UHC")).isEqualTo("Build 1v1");
        assertThat(MenuLines.variant("Block Sumô Solo", "Block Sumô")).isEqualTo("Solo");
        assertThat(MenuLines.variant("Lava", "Lava")).isEqualTo("Lava");
    }

    @Test
    void theIconAmountFollowsThePlayersBetweenOneAndSixtyFour() {
        assertThat(MenuLines.amount(0)).isEqualTo(1);
        assertThat(MenuLines.amount(53)).isEqualTo(53);
        assertThat(MenuLines.amount(235)).isEqualTo(64);
    }
}

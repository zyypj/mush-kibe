package br.com.muxe.minigame.duels.lobby;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.scoreboard.SidebarContent;
import br.com.muxe.minigame.duels.stats.domain.DuelCounters;
import br.com.muxe.minigame.duels.stats.domain.DuelStats;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class LobbySidebarTest {

    private static final List<String> FAMILIES = List.of("the_bridge", "sumo", "boxing", "bed_fight");
    private static final LobbyScoreboardSettings SETTINGS = new LobbyScoreboardSettings(
        "&b&lDUELS",
        List.of("", "{families}", "", "&fJogadores: &b{players}"),
        List.of("&e{family}: {level}", "&f Vitórias: &b{wins}", "&f Winstreak: &b{winstreak}"),
        List.of("the_bridge", "bed_fight"),
        2
    );

    @Test
    void showsTheTwoFamiliesWithTheHighestLevel() {
        DuelStats stats = stats(Map.of(
            "sumo", counters(3, 1, 400),
            "boxing", counters(9, 2, 6_000),
            "bed_fight", counters(20, 0, 2_000)
        ));

        assertThat(LobbySidebar.strongest(SETTINGS, stats, FAMILIES)).containsExactly("boxing", "bed_fight");
    }

    @Test
    void fillsTheEmptySlotsWithTheDefaultFamilies() {
        DuelStats stats = stats(Map.of("sumo", counters(1, 1, 10)));

        assertThat(LobbySidebar.strongest(SETTINGS, stats, FAMILIES)).containsExactly("sumo", "the_bridge");
        assertThat(LobbySidebar.strongest(SETTINGS, DuelStats.EMPTY, FAMILIES)).containsExactly("the_bridge", "bed_fight");
    }

    @Test
    void writesEachFamilyWithItsBadgeWinsAndWinstreak() {
        DuelStats stats = stats(Map.of(
            "the_bridge", counters(129, 0, 16_000),
            "bed_fight", counters(190, 1, 8_500)
        ));

        SidebarContent content = LobbySidebar.content(SETTINGS, stats, FAMILIES, family -> family.equals("the_bridge") ? "The Bridge" : "Bed Fight",
            level -> "[" + level + "]", 2072);

        assertThat(content.title()).isEqualTo("&b&lDUELS");
        assertThat(content.lines()).containsExactly(
            "",
            "&eThe Bridge: [20]",
            "&f Vitórias: &b129",
            "&f Winstreak: &b0",
            "&eBed Fight: [13]",
            "&f Vitórias: &b190",
            "&f Winstreak: &b1",
            "",
            "&fJogadores: &b2.072"
        );
    }

    private static DuelStats stats(Map<String, DuelCounters> families) {
        return new DuelStats(families, Map.of());
    }

    private static DuelCounters counters(long wins, long winstreak, long xp) {
        return new DuelCounters(wins, wins, 0, 0, 0, 0, winstreak, winstreak, xp);
    }
}

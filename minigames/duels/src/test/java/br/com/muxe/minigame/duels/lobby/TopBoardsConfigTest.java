package br.com.muxe.minigame.duels.lobby;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.minigame.api.lobby.top.TopBoardSettings;
import br.com.muxe.minigame.api.lobby.top.TopSelectorSettings;
import br.com.muxe.minigame.api.lobby.top.TopTexts;
import br.com.muxe.minigame.duels.DuelsPlugin;
import br.com.muxe.minigame.duels.mode.DuelModes;
import br.com.muxe.minigame.duels.mode.FamilyRules;
import java.util.List;
import org.junit.jupiter.api.Test;

class TopBoardsConfigTest {

    private static final LocalizedConfig TEXTS = LocalizedConfig.bundled(DuelsPlugin.class, "config.yml");
    private static final List<TopBoardSettings> BOARDS = TopBoardSettings.from(TEXTS.standard().getConfigurationSection("lobby.tops.boards"));
    private static final List<String> ORDER = TEXTS.standard().getStringList("lobby.tops.mode-order");

    @Test
    void theLobbyHasTheWinsLevelAndWinstreakBoardsOfTheCapture() {
        assertThat(BOARDS).extracting(TopBoardSettings::category).containsExactly("WINS", "LEVEL", "WINSTREAK");
        assertThat(BOARDS).extracting(board -> board.spot().z()).containsExactly(22.5, 27.5, 32.5);
        assertThat(BOARDS.get(1).periods()).containsExactly("TOTAL", "MONTHLY", "WEEKLY");
        assertThat(BOARDS.get(2).pages()).isEqualTo(1);
        assertThat(BOARDS.get(2).header()).contains("&b&lTOP 10");
        assertThat(BOARDS).allMatch(TopBoardSettings::modes);
    }

    @Test
    void theSelectorCyclesThroughEveryFamilyStartingWithTheBridge() {
        List<String> families = DuelModes.from(TEXTS.standard()).families().stream().map(FamilyRules::id).toList();
        TopSelectorSettings selector = TopSelectorSettings.from(TEXTS.standard().getConfigurationSection("lobby.tops.selector")).orElseThrow();

        assertThat(ORDER).containsExactlyInAnyOrderElementsOf(families);
        assertThat(ORDER.subList(0, 5)).containsExactly("the_bridge", "sumo", "boxing", "bed_fight", "fireball_fight");
        assertThat(TopModes.next(ORDER, "the_bridge")).isEqualTo("sumo");
        assertThat(TopModes.next(ORDER, ORDER.getLast())).isEqualTo("the_bridge");
        assertThat(selector.header()).isEqualTo("&b&lSELECIONAR MODO");
        assertThat(selector.spot().x()).isEqualTo(13.5);
    }

    @Test
    void thePeriodsAreNamedInTheLanguageOfTheViewer() {
        TopTexts english = TopTexts.from(TEXTS.in(Language.ENGLISH).getConfigurationSection("lobby.tops"));

        assertThat(english.periodName("TOTAL")).isEqualTo("All Time");
        assertThat(TopBoardSettings.from(TEXTS.in(Language.ENGLISH).getConfigurationSection("lobby.tops.boards")).getFirst().title()).isEqualTo("&e&lWINS {mode}");
    }
}

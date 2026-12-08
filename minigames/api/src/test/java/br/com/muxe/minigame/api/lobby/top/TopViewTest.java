package br.com.muxe.minigame.api.lobby.top;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.minigame.api.lobby.Spot;
import java.util.List;
import java.util.UUID;
import java.util.function.LongFunction;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class TopViewTest {

    private static final Spot SPOT = new Spot("lobby", 0, 0, 0, 0);
    private static final LongFunction<String> LEVELS = xp -> "[" + xp / 100 + "]";

    @Test
    void boardsReadTheirCategoryAndPeriodsAsKeys() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("vitorias.category", "wins");
        config.set("vitorias.title", "&e&lVITÓRIAS {mode}");
        config.set("vitorias.location.x", 11.5);
        config.set("vitorias.periods", List.of("weekly", "MONTHLY", "total"));

        TopBoardSettings board = TopBoardSettings.from(config).getFirst();

        assertThat(board.category()).isEqualTo("WINS");
        assertThat(board.periods()).containsExactly("WEEKLY", "MONTHLY", "TOTAL");
        assertThat(board.spot().x()).isEqualTo(11.5);
        assertThat(board.pages()).isEqualTo(TopState.PAGES);
        assertThat(board.header()).isEmpty();
    }

    @Test
    void aGameTopNamesItsModeAndPeriods() {
        TopBoardSettings board = new TopBoardSettings("vitorias", "WINS", "&e&lVITÓRIAS {mode}", SPOT, List.of("WEEKLY", "MONTHLY", "TOTAL"), true);
        TopState state = new TopState();
        state.mode("the_bridge");
        TopEntry entry = new TopEntry(1, UUID.randomUUID(), "yOlyver", 95, 0);

        List<String> lines = TopView.lines(board, texts(), state, List.of(entry), id -> "&b", LEVELS, mode -> "THE BRIDGE");

        assertThat(lines.get(1)).isEqualTo("&e&lVITÓRIAS THE BRIDGE");
        assertThat(lines.get(2)).isEqualTo("1. &byOlyver - 95");
        assertThat(lines.get(3)).isEqualTo("2. - 0");
        assertThat(lines.getLast()).isEqualTo("[Semanal] Mensal Total");
    }

    @Test
    void aSinglePageBoardKeepsItsOwnHeaderAndNeverTurnsThePage() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("winstreak.category", "WINSTREAK");
        config.set("winstreak.title", "&e&lWINSTREAK {mode}");
        config.set("winstreak.header", "&b&lTOP 10");
        config.set("winstreak.pages", 1);
        config.set("winstreak.location.x", 11.5);
        config.set("winstreak.periods", List.of("WEEKLY"));
        TopBoardSettings board = TopBoardSettings.from(config).getFirst();
        TopState state = new TopState();

        state.nextPage(board.pages());

        assertThat(state.page()).isZero();
        assertThat(TopView.lines(board, texts(), state, List.of(), id -> "", LEVELS, mode -> mode).getFirst()).isEqualTo("&b&lTOP 10");
    }

    @Test
    void theLevelTopShowsTheBadgeOfTheTotalAndTheXpOfAPeriod() {
        TopBoardSettings board = new TopBoardSettings("nivel", TopView.LEVEL, "&e&lNÍVEL", SPOT, List.of("TOTAL", "WEEKLY"), false);
        TopState state = new TopState();
        TopEntry entry = new TopEntry(1, UUID.randomUUID(), "rojq", 2_500, 32_500);

        assertThat(TopView.lines(board, texts(), state, List.of(entry), id -> "", LEVELS, mode -> mode).get(2)).isEqualTo("1. rojq - [325]");

        state.nextPeriod(2);

        assertThat(TopView.lines(board, texts(), state, List.of(entry), id -> "", LEVELS, mode -> mode).get(2)).isEqualTo("1. rojq - 2.500 XP");
        assertThat(TopView.emptyValue(board, texts(), state)).isEqualTo("0 XP");
    }

    private static TopTexts texts() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("header", "TOP ({page}/{pages})");
        config.set("entry", "{position}. {name} - {value}");
        config.set("empty", "{position}. - {value}");
        config.set("period-selected", "[{period}]");
        config.set("period-other", "{period}");
        config.set("period-names.WEEKLY", "Semanal");
        config.set("period-names.MONTHLY", "Mensal");
        config.set("period-names.TOTAL", "Total");
        return TopTexts.from(config);
    }
}

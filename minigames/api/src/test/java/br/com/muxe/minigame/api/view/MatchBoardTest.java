package br.com.muxe.minigame.api.view;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.minigame.api.match.Match;
import br.com.muxe.minigame.api.match.MatchFixtures;
import br.com.muxe.minigame.api.match.TestArena;
import br.com.muxe.minigame.api.settings.BoardSettings;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class MatchBoardTest {

    private static final MatchBoard BOARD = new MatchBoard(BoardSettings.from(board()));

    @Test
    void aVariantReplacesTheTitleAndThePlayingLinesAndSplitsMultiLineValues() {
        Match match = started();

        List<String> lines = BOARD.lines(match, UUID.randomUUID(), Language.PORTUGUESE, "Sumô 1v1", Optional.empty(),
            Map.of("elapsed", "0:14", "fighters", "&9tadeu: &720ms\n&ctadeudobw: &730ms", "winstreak", "2"), Optional.of("sumo"));

        assertThat(BOARD.title(Optional.of("sumo"))).isEqualTo("&e&lSUMÔ");
        assertThat(lines).containsExactly("&8" + match.label(), "", "Tempo: &a0:14", "", "&9tadeu: &720ms", "&ctadeudobw: &730ms", "", "Winstreak: &72", "",
            "&amuxe.com.br");
    }

    @Test
    void anUnknownOrMissingVariantKeepsTheStandardBoard() {
        Match match = started();

        assertThat(BOARD.title(Optional.of("classic"))).isEqualTo("&e&lDUELS");
        assertThat(BOARD.title(Optional.empty())).isEqualTo("&e&lDUELS");
        assertThat(BOARD.lines(match, UUID.randomUUID(), Language.PORTUGUESE, "Classic 1v1", Optional.empty(), Map.of(), Optional.of("classic")))
            .containsExactly("Winstreak: 0");
    }

    private static Match started() {
        Match match = MatchFixtures.match(MatchFixtures.ONE_V_ONE, TestArena.RED_BLUE, false);
        MatchFixtures.join(match, "tadeu");
        MatchFixtures.join(match, "tadeudobw");
        match.start(List.of(), Instant.EPOCH);
        return match;
    }

    private static YamlConfiguration board() {
        YamlConfiguration board = new YamlConfiguration();
        board.set("title", "&e&lDUELS");
        board.set("playing", List.of("Winstreak: {winstreak}"));
        board.set("variants.sumo.title", "&e&lSUMÔ");
        board.set("variants.sumo.playing", List.of("&8{code}", "", "Tempo: &a{elapsed}", "", "{fighters}", "", "Winstreak: &7{winstreak}", "", "&amuxe.com.br"));
        return board;
    }
}

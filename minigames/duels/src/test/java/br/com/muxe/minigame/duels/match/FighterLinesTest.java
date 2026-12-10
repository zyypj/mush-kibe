package br.com.muxe.minigame.duels.match;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.minigame.duels.match.FighterLines.Fighter;
import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

class FighterLinesTest {

    @Test
    void eachFighterIsOneLineWithTheirPing() {
        String lines = FighterLines.of(List.of(new Fighter("§9tadeu", OptionalInt.of(22)), new Fighter("§ctadeudobw", OptionalInt.of(30))), "{player}: &7{ping}ms");

        assertThat(lines.split(FighterLines.SEPARATOR)).containsExactly("§9tadeu: &722ms", "§ctadeudobw: &730ms");
    }

    @Test
    void anUnknownPingShowsAQuestionMarkAndNobodyLeftIsAnEmptyBlock() {
        assertThat(FighterLines.of(List.of(new Fighter("§9tadeu", OptionalInt.empty())), "{player}: &7{ping}ms")).isEqualTo("§9tadeu: &7?ms");
        assertThat(FighterLines.of(List.of(), "{player}: &7{ping}ms")).isEmpty();
    }
}

package br.com.muxe.core.bukkit.play.menu;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.common.play.domain.PlayTopEntry;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TopLinesTest {

    private static final List<String> LINES = List.of("&a 1º &7{name}: &e{value}", "&e 2º &7{name}: &e{value}", "&c 3º &7{name}: &e{value}");

    private final PlayTopEntry first = new PlayTopEntry(UUID.randomUUID(), "shinyruins", 6);

    @Test
    void theMissingPositionsAreFilledWithNobody() {
        TopLines top = new TopLines(LINES, "...", Optional.empty());

        assertThat(top.render(List.of(first), id -> "&7")).containsExactly("&a 1º &7&7shinyruins: &e6", "&e 2º &7...: &e0", "&c 3º &7...: &e0");
    }

    @Test
    void withAnEmptyLineOnlyThePlayersInTheTopAreShown() {
        TopLines top = new TopLines(LINES, "...", Optional.of("&7 Ninguém ainda."));

        assertThat(top.render(List.of(), id -> "&7")).containsExactly("&7 Ninguém ainda.");
        assertThat(top.render(List.of(first), id -> "&6")).containsExactly("&a 1º &7&6shinyruins: &e6");
    }
}

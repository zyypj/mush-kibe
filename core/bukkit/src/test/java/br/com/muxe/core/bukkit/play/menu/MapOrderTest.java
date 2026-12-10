package br.com.muxe.core.bukkit.play.menu;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.play.network.ArenaInfo;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class MapOrderTest {

    private final List<ArenaInfo> arenas = List.of(
        new ArenaInfo("solo", "farol", "Farol"),
        new ArenaInfo("solo", "aurora", "Aurora"),
        new ArenaInfo("solo", "casa", "Casa na Árvore"),
        new ArenaInfo("solo", "bosque", "Bosque"));

    @Test
    void favouritesComeFirstThenTheRestEachInAlphabeticalOrder() {
        assertThat(MapOrder.order(arenas, Set.of("farol", "bosque"), Optional.empty())).extracting(ArenaInfo::name)
            .containsExactly("bosque", "farol", "aurora", "casa");
    }

    @Test
    void theSearchIgnoresAccentsAndCase() {
        assertThat(MapOrder.order(arenas, Set.of(), Optional.of("ARVORE"))).extracting(ArenaInfo::name).containsExactly("casa");
        assertThat(MapOrder.order(arenas, Set.of(), Optional.of("  "))).hasSize(4);
        assertThat(MapOrder.order(arenas, Set.of(), Optional.of("nada"))).isEmpty();
    }
}

package br.com.muxe.minigame.duels.lobby.npc;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.minigame.api.lobby.npc.LobbyNpcs;
import java.util.Set;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;

class DuelsNpcActionTest {

    private final Predicate<String> families = Set.of("classic", "sumo")::contains;

    @Test
    void theStatisticsNpcOpensTheStatistics() {
        assertThat(DuelsNpcAction.of(LobbyNpcs.PERSONAL_ACTION, families)).isEqualTo(DuelsNpcAction.STATISTICS);
    }

    @Test
    void theOtherNpcsKeepTheirMenus() {
        assertThat(DuelsNpcAction.of("todos", families)).isEqualTo(DuelsNpcAction.ALL_MODES);
        assertThat(DuelsNpcAction.of("missoes", families)).isEqualTo(DuelsNpcAction.MISSIONS);
        assertThat(DuelsNpcAction.of("sumo", families)).isEqualTo(DuelsNpcAction.FAMILY);
        assertThat(DuelsNpcAction.of("nenhuma", families)).isEqualTo(DuelsNpcAction.NONE);
    }
}

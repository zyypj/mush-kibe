package br.com.muxe.minigame.api.lobby.npc;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.npc.NpcDirectory;
import br.com.muxe.minigame.api.lobby.Spot;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class LobbyNpcsListingTest {

    @Test
    void theLobbyNpcsFromTheConfigAreListedWithTheirActionAndPlace() {
        LobbyNpc solo = new LobbyNpc("solo", "mode:solo", new Spot("lobby", 12.5, 64, -3.25, 90), Optional.empty(), List.of(), List.of());

        assertThat(LobbyNpcs.listed("Muxe-BedWars", List.of(solo)))
            .containsExactly(new NpcDirectory.Listed("Muxe-BedWars", "solo", "mode:solo", "lobby 12.5, 64.0, -3.3"));
    }
}

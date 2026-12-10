package br.com.muxe.core.bukkit.npc;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class NpcDirectoryTest {

    @Test
    void everyPluginListsItsNpcsUntilItClearsThem() {
        NpcDirectory directory = new NpcDirectory();
        directory.provide("Muxe-Duels", () -> List.of(new NpcDirectory.Listed("Muxe-Duels", "sumo", "mode:sumo", "lobby 1.0, 2.0, 3.0")));
        directory.provide("Muxe-BedWars", () -> List.of(
            new NpcDirectory.Listed("Muxe-BedWars", "solo", "mode:solo", "lobby 0.0, 0.0, 0.0"),
            new NpcDirectory.Listed("Muxe-BedWars", "duplas", "mode:duplas", "lobby 0.0, 0.0, 0.0")));

        assertThat(directory.all()).extracting(NpcDirectory.Listed::id).containsExactly("duplas", "solo", "sumo");

        directory.clear("Muxe-BedWars");

        assertThat(directory.all()).extracting(NpcDirectory.Listed::id).containsExactly("sumo");
    }
}

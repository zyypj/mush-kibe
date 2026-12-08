package br.com.muxe.minigame.api.lobby.npc;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class NpcLinesTest {

    @Test
    void npcLinesCountPlayersAndBlink() {
        assertThat(NpcLines.of(List.of("{blink}&lNOVO!", "&e{players} jogando"), 2072, "&d")).containsExactly("&d&lNOVO!", "&e2.072 jogando");
        assertThat(NpcLines.blink(List.of("&f", "&d"), 0, 500)).isEqualTo("&f");
        assertThat(NpcLines.blink(List.of("&f", "&d"), 700, 500)).isEqualTo("&d");
        assertThat(NpcLines.blink(List.of(), 700, 500)).isEmpty();
    }
}

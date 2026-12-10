package br.com.muxe.core.bukkit.play.matchmaking;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.common.language.domain.Language;
import org.junit.jupiter.api.Test;

class JoinMessagesTest {

    private final LocalizedConfig texts = LocalizedConfig.bundled(JoinMessagesTest.class, "config.yml");

    @Test
    void theCoreSendsTheRoomMessagesOfEveryGameAsInTheReference() {
        assertThat(texts.standard().getString("messages.room-requesting")).isEqualTo("&aSolicitando nova sala...");
        assertThat(texts.standard().getString("messages.room-sending")).isEqualTo("&aEnviando para {room}...");
        assertThat(texts.standard().getString("messages.room-created")).isEqualTo("&aSala criada!");
        assertThat(texts.standard().getString("messages.room-unavailable")).isEqualTo("&cNenhuma sala de &f{mode} &cdisponível no momento.");
        assertThat(texts.in(Language.ENGLISH).getString("messages.room-unavailable")).isEqualTo("&cNo &f{mode} &croom available right now.");
    }
}

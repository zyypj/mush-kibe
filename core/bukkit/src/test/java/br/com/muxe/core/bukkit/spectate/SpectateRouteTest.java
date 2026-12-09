package br.com.muxe.core.bukkit.spectate;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.common.network.player.PlayerLocateResponse;
import br.com.muxe.core.common.network.spectate.SpectateStatus;
import org.junit.jupiter.api.Test;

class SpectateRouteTest {

    @Test
    void aPlayerOnThisServerIsWatchedHereAndAnywhereElseThroughTheirServer() {
        assertThat(SpectateRoute.of("duels-1", new PlayerLocateResponse(true, "LoneRival", "duels-1"))).isEqualTo(SpectateRoute.HERE);
        assertThat(SpectateRoute.of("lobby-1", new PlayerLocateResponse(true, "LoneRival", "duels-1"))).isEqualTo(SpectateRoute.REMOTE);
        assertThat(SpectateRoute.of("lobby-1", PlayerLocateResponse.offline("LoneRival"))).isEqualTo(SpectateRoute.OFFLINE);
    }

    @Test
    void everyAnswerHasAMessage() {
        assertThat(SpectateService.messageKey(SpectateStatus.ACCEPTED)).isEqualTo("spectate-sending");
        assertThat(SpectateService.messageKey(SpectateStatus.NOT_PLAYING)).isEqualTo("spectate-not-playing");
        assertThat(SpectateService.messageKey(SpectateStatus.DISABLED)).isEqualTo("spectate-disabled");
    }
}

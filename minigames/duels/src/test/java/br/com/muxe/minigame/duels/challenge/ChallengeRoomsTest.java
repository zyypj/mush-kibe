package br.com.muxe.minigame.duels.challenge;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.bukkit.play.network.ArenaInfo;
import br.com.muxe.core.bukkit.play.network.RoomInfo;
import br.com.muxe.core.bukkit.play.network.RoomsPacket;
import java.util.List;
import org.junit.jupiter.api.Test;

class ChallengeRoomsTest {

    @Test
    void theRoomGoesToTheLeastBusyServerWithAnArenaOfTheMode() {
        RoomsPacket busy = new RoomsPacket("duels", "duels-1", List.of(new RoomInfo("A", "sumo", "sumo_1", false, 2, 2)), List.of(new ArenaInfo("sumo", "sumo_1", "Sumô")));
        RoomsPacket quiet = new RoomsPacket("duels", "duels-2", List.of(), List.of(new ArenaInfo("sumo", "sumo_1", "Sumô")));
        RoomsPacket other = new RoomsPacket("duels", "duels-3", List.of(), List.of(new ArenaInfo("boxing", "boxing_1", "Boxing")));

        assertThat(ChallengeRooms.server(List.of(busy, quiet, other), "sumo")).contains("duels-2");
        assertThat(ChallengeRooms.server(List.of(busy, other), "sumo")).contains("duels-1");
        assertThat(ChallengeRooms.server(List.of(other), "sumo")).isEmpty();
    }
}

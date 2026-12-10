package br.com.muxe.core.bukkit.play.network;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.common.messaging.codec.PacketReader;
import br.com.muxe.core.common.messaging.codec.PacketWriter;
import java.util.List;
import org.junit.jupiter.api.Test;

class RoomsPacketTest {

    @Test
    void eachRoomCarriesItsGameItsPingAndTheSizeOfEachArena() {
        RoomsPacket packet = new RoomsPacket("duels", "duels-1", List.of(new RoomInfo("aaaaaa", "sumo", "sumo_1", true, 1, 2, 87), new RoomInfo("bbbbbb", "sumo", "sumo_1", true, 0, 2)),
            List.of(new ArenaInfo("sumo", "sumo_1", "Sumô", 2)));
        PacketWriter out = new PacketWriter();
        RoomsPacket.CODEC.encode(packet, out);
        PacketReader in = new PacketReader(out.toByteArray());

        RoomsPacket decoded = RoomsPacket.CODEC.decode(in);
        in.ensureFullyRead();

        assertThat(decoded).isEqualTo(packet);
        assertThat(decoded.rooms().get(1).knowsPing()).isFalse();
        assertThat(decoded.game()).isEqualTo("duels");
        assertThat(decoded.arenas().getFirst().maxPlayers()).isEqualTo(2);
        assertThat(PlayPackets.ROOMS.version()).isEqualTo(3);
    }
}

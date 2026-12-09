package br.com.muxe.core.common.network.spectate;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.common.messaging.codec.PacketReader;
import br.com.muxe.core.common.messaging.codec.PacketWriter;
import br.com.muxe.core.common.messaging.packet.Packet;
import br.com.muxe.core.common.messaging.packet.PacketRegistry;
import br.com.muxe.core.common.messaging.packet.PacketType;
import br.com.muxe.core.common.network.NetworkPackets;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SpectatePacketsTest {

    @Test
    void theSpectatePacketsSurviveTheWire() {
        assertRoundTrip(SpectateRequest.TYPE, new SpectateRequest(UUID.randomUUID(), "LoneRival", true));
        for (SpectateStatus status : SpectateStatus.values()) {
            assertRoundTrip(SpectateReply.TYPE, new SpectateReply(status));
        }
    }

    @Test
    void everyServerKnowsTheSpectatePackets() {
        PacketRegistry registry = NetworkPackets.registerAll(new PacketRegistry());

        List.of(SpectateRequest.TYPE, SpectateReply.TYPE).forEach(type -> assertThat(registry.find(type.id(), 1)).isPresent());
    }

    private static <T extends Packet> void assertRoundTrip(PacketType<T> type, T packet) {
        PacketWriter out = new PacketWriter();
        type.codec().encode(packet, out);
        PacketReader in = new PacketReader(out.toByteArray());
        T decoded = type.codec().decode(in);
        in.ensureFullyRead();
        assertThat(decoded).isEqualTo(packet);
    }
}

package br.com.muxe.minigame.duels.challenge;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.common.messaging.codec.PacketReader;
import br.com.muxe.core.common.messaging.codec.PacketWriter;
import br.com.muxe.core.common.messaging.packet.Packet;
import br.com.muxe.core.common.messaging.packet.PacketType;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ChallengePacketsTest {

    @Test
    void theChallengePacketsSurviveTheWire() {
        assertRoundTrip(DuelChallengePacket.TYPE, new DuelChallengePacket(UUID.randomUUID(), "tadeu", "LoneRival", "the_bridge", "bridge_1"));
        for (ChallengeStatus status : ChallengeStatus.values()) {
            assertRoundTrip(DuelChallengeReply.TYPE, new DuelChallengeReply(status));
        }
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

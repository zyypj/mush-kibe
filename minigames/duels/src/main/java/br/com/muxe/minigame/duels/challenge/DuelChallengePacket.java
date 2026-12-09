package br.com.muxe.minigame.duels.challenge;

import br.com.muxe.core.common.messaging.codec.PacketCodec;
import br.com.muxe.core.common.messaging.packet.DeliveryPolicy;
import br.com.muxe.core.common.messaging.packet.Packet;
import br.com.muxe.core.common.messaging.packet.PacketType;
import java.time.Duration;
import java.util.Objects;
import java.util.UUID;

public record DuelChallengePacket(UUID challenger, String challengerName, String target, String mode, String arena) implements Packet {

    public static final PacketType<DuelChallengePacket> TYPE = PacketType.of(
        "duels.challenge",
        DuelChallengePacket.class,
        PacketCodec.of(
            (packet, out) -> out.writeUuid(packet.challenger()).writeString(packet.challengerName()).writeString(packet.target()).writeString(packet.mode())
                .writeString(packet.arena()),
            in -> new DuelChallengePacket(in.readUuid(), in.readString(), in.readString(), in.readString(), in.readString())
        ),
        DeliveryPolicy.standard().withMaxAge(Duration.ofSeconds(5))
    );

    public DuelChallengePacket {
        Objects.requireNonNull(challenger, "challenger");
        Objects.requireNonNull(challengerName, "challengerName");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(mode, "mode");
        Objects.requireNonNull(arena, "arena");
    }
}

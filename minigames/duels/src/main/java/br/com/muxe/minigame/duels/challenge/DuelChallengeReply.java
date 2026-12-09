package br.com.muxe.minigame.duels.challenge;

import br.com.muxe.core.common.messaging.codec.PacketCodec;
import br.com.muxe.core.common.messaging.packet.DeliveryPolicy;
import br.com.muxe.core.common.messaging.packet.Packet;
import br.com.muxe.core.common.messaging.packet.PacketType;
import java.time.Duration;
import java.util.Objects;

public record DuelChallengeReply(ChallengeStatus status) implements Packet {

    public static final PacketType<DuelChallengeReply> TYPE = PacketType.of(
        "duels.challenge_reply",
        DuelChallengeReply.class,
        PacketCodec.of(
            (packet, out) -> out.writeString(packet.status().name()),
            in -> new DuelChallengeReply(ChallengeStatus.valueOf(in.readString()))
        ),
        DeliveryPolicy.standard().withMaxAge(Duration.ofSeconds(5))
    );

    public DuelChallengeReply {
        Objects.requireNonNull(status, "status");
    }
}

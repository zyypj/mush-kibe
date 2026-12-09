package br.com.muxe.core.common.network.spectate;

import br.com.muxe.core.common.messaging.codec.PacketCodec;
import br.com.muxe.core.common.messaging.packet.DeliveryPolicy;
import br.com.muxe.core.common.messaging.packet.Packet;
import br.com.muxe.core.common.messaging.packet.PacketType;
import java.time.Duration;
import java.util.Objects;

public record SpectateReply(SpectateStatus status) implements Packet {

    public static final PacketType<SpectateReply> TYPE = PacketType.of(
        "spectate.reply",
        SpectateReply.class,
        PacketCodec.of(
            (packet, out) -> out.writeString(packet.status().name()),
            in -> new SpectateReply(SpectateStatus.valueOf(in.readString()))
        ),
        DeliveryPolicy.standard().withMaxAge(Duration.ofSeconds(5))
    );

    public SpectateReply {
        Objects.requireNonNull(status, "status");
    }
}

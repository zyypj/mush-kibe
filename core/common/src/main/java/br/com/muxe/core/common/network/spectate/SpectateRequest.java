package br.com.muxe.core.common.network.spectate;

import br.com.muxe.core.common.messaging.codec.PacketCodec;
import br.com.muxe.core.common.messaging.packet.DeliveryPolicy;
import br.com.muxe.core.common.messaging.packet.Packet;
import br.com.muxe.core.common.messaging.packet.PacketType;
import java.time.Duration;
import java.util.Objects;
import java.util.UUID;

public record SpectateRequest(UUID viewer, String target, boolean bypass) implements Packet {

    public static final PacketType<SpectateRequest> TYPE = PacketType.of(
        "spectate.request",
        SpectateRequest.class,
        PacketCodec.of(
            (packet, out) -> out.writeUuid(packet.viewer()).writeString(packet.target()).writeBoolean(packet.bypass()),
            in -> new SpectateRequest(in.readUuid(), in.readString(), in.readBoolean())
        ),
        DeliveryPolicy.standard().withMaxAge(Duration.ofSeconds(5))
    );

    public SpectateRequest {
        Objects.requireNonNull(viewer, "viewer");
        Objects.requireNonNull(target, "target");
    }
}

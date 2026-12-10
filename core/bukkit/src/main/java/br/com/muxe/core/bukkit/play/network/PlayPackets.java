package br.com.muxe.core.bukkit.play.network;

import br.com.muxe.core.common.messaging.packet.DeliveryPolicy;
import br.com.muxe.core.common.messaging.packet.PacketRegistry;
import br.com.muxe.core.common.messaging.packet.PacketType;
import java.time.Duration;

public final class PlayPackets {

    public static final PacketType<RoomsPacket> ROOMS = new PacketType<>("play.rooms", RoomsPacket.VERSION, RoomsPacket.class, RoomsPacket.CODEC,
        DeliveryPolicy.volatileState(Duration.ofSeconds(10)));
    public static final PacketType<JoinRoomRequest> JOIN_REQUEST = new PacketType<>("play.join_request", JoinRoomRequest.VERSION, JoinRoomRequest.class,
        JoinRoomRequest.CODEC, DeliveryPolicy.standard().withMaxAge(Duration.ofSeconds(5)));
    public static final PacketType<JoinRoomReply> JOIN_REPLY = PacketType.of("play.join_reply", JoinRoomReply.class, JoinRoomReply.CODEC,
        DeliveryPolicy.standard().withMaxAge(Duration.ofSeconds(5)));

    private PlayPackets() {
    }

    public static void registerAll(PacketRegistry registry) {
        registry.register(ROOMS).register(JOIN_REQUEST).register(JOIN_REPLY);
    }
}

package br.com.muxe.minigame.duels.challenge;

import br.com.muxe.core.bukkit.play.network.RoomInfo;
import br.com.muxe.core.bukkit.play.network.RoomsPacket;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class ChallengeRooms {

    private ChallengeRooms() {
    }

    public static Optional<String> server(List<RoomsPacket> servers, String mode) {
        return servers.stream()
            .filter(server -> server.arenas().stream().anyMatch(arena -> arena.mode().equals(mode)))
            .min(Comparator.comparingInt(ChallengeRooms::players))
            .map(RoomsPacket::serverId);
    }

    private static int players(RoomsPacket server) {
        return server.rooms().stream().mapToInt(RoomInfo::players).sum();
    }
}

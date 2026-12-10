package br.com.muxe.core.bukkit.play.matchmaking;

import br.com.muxe.core.bukkit.play.network.RoomInfo;

public record PingWindow(int ping, int range) {

    public PingWindow {
        if (ping < 0 || range < 0) {
            throw new IllegalArgumentException("A ping window needs a ping and a range of zero or more");
        }
    }

    public boolean accepts(RoomInfo room) {
        return room.players() == 0 || !room.knowsPing() || Math.abs(room.ping() - ping) <= range;
    }
}

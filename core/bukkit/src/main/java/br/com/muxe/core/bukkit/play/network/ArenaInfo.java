package br.com.muxe.core.bukkit.play.network;

import br.com.muxe.core.common.messaging.codec.PacketReader;
import br.com.muxe.core.common.messaging.codec.PacketWriter;

public record ArenaInfo(String mode, String name, String displayName, int maxPlayers) {

    public static final int UNKNOWN_SIZE = 0;

    public ArenaInfo(String mode, String name, String displayName) {
        this(mode, name, displayName, UNKNOWN_SIZE);
    }

    public static void write(PacketWriter out, ArenaInfo arena) {
        out.writeString(arena.mode()).writeString(arena.name()).writeString(arena.displayName()).writeVarInt(Math.max(UNKNOWN_SIZE, arena.maxPlayers()));
    }

    public static ArenaInfo read(PacketReader in) {
        return new ArenaInfo(in.readString(), in.readString(), in.readString(), in.readVarInt());
    }
}

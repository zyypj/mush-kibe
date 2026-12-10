package br.com.muxe.core.bukkit.play;

import br.com.muxe.core.bukkit.api.MuxeCore;
import br.com.muxe.core.bukkit.play.matchmaking.MatchConnector;
import br.com.muxe.core.bukkit.play.network.PlayPackets;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.Player;

public final class PlayNetwork {

    private final MuxeCore core;
    private final MessageCatalog messages;
    private final ModeNaming names;
    private final Map<String, MatchConnector> connectors = new ConcurrentHashMap<>();

    public PlayNetwork(MuxeCore core, MessageCatalog messages, ModeNaming names) {
        this.core = core;
        this.messages = messages;
        this.names = names;
    }

    public void start() {
        PlayPackets.registerAll(core.packetRegistry());
        core.packets().subscribe(PlayPackets.ROOMS, context -> connector(context.packet().game()).directory().update(context.packet()));
    }

    public MatchConnector connector(String game) {
        return connectors.computeIfAbsent(game, id -> new MatchConnector(id, core, messages, (player, mode) -> names.name(player, id, mode)));
    }

    @FunctionalInterface
    public interface ModeNaming {

        String name(Player player, String game, String mode);
    }
}

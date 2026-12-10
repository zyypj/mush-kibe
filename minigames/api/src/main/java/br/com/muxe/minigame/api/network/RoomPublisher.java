package br.com.muxe.minigame.api.network;

import br.com.muxe.core.bukkit.api.MuxeCore;
import br.com.muxe.core.bukkit.play.network.JoinRoomReply;
import br.com.muxe.core.bukkit.play.network.JoinRoomRequest;
import br.com.muxe.core.bukkit.play.network.PlayPackets;
import br.com.muxe.core.bukkit.play.network.RoomsPacket;
import br.com.muxe.core.common.messaging.channel.PacketTarget;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.logging.Level;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class RoomPublisher {

    public static final long PERIOD_TICKS = 40L;

    private final Plugin plugin;
    private final MuxeCore core;
    private final RoomSource rooms;
    private final String game;
    private final List<Consumer<RoomsPacket>> listeners = new ArrayList<>();
    private BukkitTask task;

    public RoomPublisher(Plugin plugin, MuxeCore core, RoomSource rooms, String game) {
        this.game = game;
        this.plugin = plugin;
        this.core = core;
        this.rooms = rooms;
    }

    public void start() {
        core.packets().subscribe(PlayPackets.JOIN_REQUEST, context -> {
            JoinRoomRequest request = context.packet();
            if (!request.game().equals(game)) {
                return;
            }
            CompletableFuture.supplyAsync(() -> rooms.reserve(request.playerId(), request.companions(), request.mode(), request.wantedArena(), request.wantedRoom()), core.mainThread())
                .thenAccept(reserved -> context.reply(reserved.map(found -> JoinRoomReply.reserved(found.code(), found.created())).orElse(JoinRoomReply.refused())))
                .exceptionally(error -> {
                    plugin.getLogger().log(Level.WARNING, "Could not reserve a room for " + request.playerId(), error);
                    context.reply(JoinRoomReply.refused());
                    return null;
                });
        });
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::publish, PERIOD_TICKS, PERIOD_TICKS);
    }

    public void onPublish(Consumer<RoomsPacket> listener) {
        listeners.add(listener);
    }

    public void stop() {
        Optional.ofNullable(task).ifPresent(BukkitTask::cancel);
    }

    private void publish() {
        RoomsPacket packet = new RoomsPacket(game, core.identity().id(), rooms.summaries(), rooms.arenas());
        listeners.forEach(listener -> listener.accept(packet));
        core.packets().publish(PacketTarget.broadcast(), packet).exceptionally(error -> {
            plugin.getLogger().log(Level.FINE, "Could not publish the rooms", error);
            return null;
        });
    }
}

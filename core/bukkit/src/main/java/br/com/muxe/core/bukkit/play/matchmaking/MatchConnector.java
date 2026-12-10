package br.com.muxe.core.bukkit.play.matchmaking;

import br.com.muxe.core.bukkit.api.MuxeCore;
import br.com.muxe.core.bukkit.play.network.JoinRoomReply;
import br.com.muxe.core.bukkit.play.network.JoinRoomRequest;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.core.common.messaging.channel.PacketTarget;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import org.bukkit.entity.Player;

public final class MatchConnector {

    public static final Duration DIRECTORY_TIME_TO_LIVE = Duration.ofSeconds(10);

    private final String game;
    private final MuxeCore core;
    private final MessageCatalog messages;
    private final ModeLabel modeNames;
    private final RoomDirectory directory;
    private final Set<UUID> pending = ConcurrentHashMap.newKeySet();
    private volatile LocalJoin local = (player, request) -> false;
    private volatile Function<Player, Optional<PingWindow>> windows = player -> Optional.empty();

    public MatchConnector(String game, MuxeCore core, MessageCatalog messages, ModeLabel modeNames) {
        this.game = game;
        this.core = core;
        this.messages = messages;
        this.modeNames = modeNames;
        this.directory = new RoomDirectory(core.clock(), DIRECTORY_TIME_TO_LIVE);
    }

    public String game() {
        return game;
    }

    public RoomDirectory directory() {
        return directory;
    }

    public void joinHereWith(LocalJoin local) {
        this.local = local;
    }

    public void matchPingsWith(Function<Player, Optional<PingWindow>> source) {
        this.windows = source;
    }

    public void join(Player player, String mode, Optional<String> arena) {
        UUID id = player.getUniqueId();
        PartyCheck check = PartyCheck.of(core.parties(), id, directory.maxPlayers(mode));
        if (check.refusal().isPresent()) {
            player.sendMessage(messages.get(player, check.refusal().get()));
            return;
        }
        List<UUID> companions = check.companions();
        Optional<Matchmaker.Target> target = Matchmaker.plan(directory.alive(), mode, arena, 1 + companions.size(), windows.apply(player));
        if (target.isEmpty()) {
            unavailable(player, mode);
            return;
        }
        if (!pending.add(id)) {
            return;
        }
        JoinNotices.beforeRequest(target.get()).forEach(key -> player.sendMessage(messages.get(player, key)));
        JoinRoomRequest request = new JoinRoomRequest(game, id, mode, arena.orElse(""), target.get().roomCode(), companions);
        if (target.get().serverId().equals(core.identity().id())) {
            pending.remove(id);
            if (!local.join(player, request)) {
                unavailable(player, mode);
            }
            return;
        }
        core.packets().request(PacketTarget.server(target.get().serverId()), request, JoinRoomReply.class, core.requestTimeout())
            .whenCompleteAsync((reply, error) -> {
                pending.remove(id);
                if (!player.isOnline()) {
                    return;
                }
                if (error != null || reply == null || !reply.accepted()) {
                    unavailable(player, mode);
                    return;
                }
                JoinNotices.afterReply(reply).forEach(key -> player.sendMessage(messages.get(player, key, "room", reply.roomCode())));
                core.network().connectToServer(id, target.get().serverId()).exceptionally(failure -> {
                    core.mainThread().execute(() -> unavailable(player, mode));
                    return null;
                });
                companions.forEach(companion -> core.network().connectToServer(companion, target.get().serverId()));
            }, core.mainThread());
    }

    private void unavailable(Player player, String mode) {
        player.sendMessage(messages.get(player, "room-unavailable", "mode", modeNames.of(player, mode)));
    }

    @FunctionalInterface
    public interface LocalJoin {

        boolean join(Player player, JoinRoomRequest request);
    }

    @FunctionalInterface
    public interface ModeLabel {

        String of(Player player, String mode);
    }
}

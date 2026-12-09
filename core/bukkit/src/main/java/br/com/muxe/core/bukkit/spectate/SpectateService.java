package br.com.muxe.core.bukkit.spectate;

import br.com.muxe.core.bukkit.api.MuxeCore;
import br.com.muxe.core.common.messaging.channel.PacketTarget;
import br.com.muxe.core.common.network.player.PlayerLocateRequest;
import br.com.muxe.core.common.network.player.PlayerLocateResponse;
import br.com.muxe.core.common.network.spectate.SpectateReply;
import br.com.muxe.core.common.network.spectate.SpectateRequest;
import br.com.muxe.core.common.network.spectate.SpectateStatus;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.entity.Player;

public final class SpectateService {

    public static final String BYPASS = "muxe.spectate.bypass";
    public static final String SELF = "spectate-self";
    public static final String OFFLINE = "spectate-offline";
    public static final String SENDING = "spectate-sending";
    public static final String FAILED = "spectate-failed";

    private final MuxeCore core;
    private final Logger logger;
    private volatile Spectatable spectatable = Spectatable.NOTHING;

    public SpectateService(MuxeCore core, Logger logger) {
        this.core = core;
        this.logger = logger;
    }

    public void start() {
        core.packets().subscribe(SpectateRequest.TYPE, context -> {
            SpectateRequest request = context.packet();
            CompletableFuture.supplyAsync(() -> spectatable.prepare(request.viewer(), request.target(), request.bypass(), false), core.mainThread())
                .thenAccept(status -> context.reply(new SpectateReply(status)))
                .exceptionally(error -> {
                    logger.log(Level.WARNING, "Could not prepare a spectator for " + request.target(), error);
                    context.reply(new SpectateReply(SpectateStatus.NOT_PLAYING));
                    return null;
                });
        });
    }

    public void provide(Spectatable provider) {
        this.spectatable = Objects.requireNonNull(provider, "provider");
    }

    public void spectate(Player viewer, String target) {
        if (target.equalsIgnoreCase(viewer.getName())) {
            viewer.sendMessage(core.messages().get(viewer, SELF));
            return;
        }
        boolean bypass = viewer.hasPermission(BYPASS);
        core.packets().request(PacketTarget.proxy(), new PlayerLocateRequest(target), PlayerLocateResponse.class, core.requestTimeout())
            .whenCompleteAsync((located, error) -> {
                if (!viewer.isOnline()) {
                    return;
                }
                if (error != null) {
                    viewer.sendMessage(core.messages().get(viewer, FAILED, "player", target));
                    return;
                }
                String name = located.username();
                switch (SpectateRoute.of(core.identity().id(), located)) {
                    case OFFLINE -> viewer.sendMessage(core.messages().get(viewer, OFFLINE, "player", name));
                    case HERE -> answer(viewer, name, spectatable.prepare(viewer.getUniqueId(), name, bypass, true), false);
                    case REMOTE -> ask(viewer, name, located.serverId(), bypass);
                }
            }, core.mainThread());
    }

    private void ask(Player viewer, String target, String serverId, boolean bypass) {
        core.packets().request(PacketTarget.server(serverId), new SpectateRequest(viewer.getUniqueId(), target, bypass), SpectateReply.class, core.requestTimeout())
            .whenCompleteAsync((reply, error) -> {
                if (!viewer.isOnline()) {
                    return;
                }
                if (error != null || reply == null) {
                    viewer.sendMessage(core.messages().get(viewer, FAILED, "player", target));
                    return;
                }
                answer(viewer, target, reply.status(), true);
                if (reply.status() == SpectateStatus.ACCEPTED) {
                    core.network().connectToServer(viewer.getUniqueId(), serverId).exceptionally(failure -> {
                        core.mainThread().execute(() -> viewer.sendMessage(core.messages().get(viewer, FAILED, "player", target)));
                        return null;
                    });
                }
            }, core.mainThread());
    }

    private void answer(Player viewer, String target, SpectateStatus status, boolean travelling) {
        if (status == SpectateStatus.ACCEPTED && !travelling) {
            return;
        }
        viewer.sendMessage(core.messages().get(viewer, messageKey(status), "player", target));
    }

    public static String messageKey(SpectateStatus status) {
        return switch (status) {
            case ACCEPTED -> SENDING;
            case NOT_PLAYING -> "spectate-not-playing";
            case DISABLED -> "spectate-disabled";
        };
    }
}

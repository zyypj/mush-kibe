package br.com.muxe.minigame.duels.lobby.challenge;

import br.com.muxe.core.bukkit.api.MuxeCore;
import br.com.muxe.core.bukkit.play.matchmaking.MatchConnector;
import br.com.muxe.core.bukkit.play.menu.PlayMenus;
import br.com.muxe.core.bukkit.text.ChatButton;
import br.com.muxe.core.bukkit.text.ClickableText;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.core.common.customroom.domain.RoomOptions;
import br.com.muxe.core.common.messaging.channel.PacketTarget;
import br.com.muxe.core.common.network.customroom.CreateCustomRoomReply;
import br.com.muxe.core.common.network.customroom.CreateCustomRoomRequest;
import br.com.muxe.core.common.network.player.PlayerLocateRequest;
import br.com.muxe.core.common.network.player.PlayerLocateResponse;
import br.com.muxe.core.common.server.directory.ServerStatus;
import br.com.muxe.minigame.duels.challenge.Challenge;
import br.com.muxe.minigame.duels.challenge.ChallengeRooms;
import br.com.muxe.minigame.duels.challenge.ChallengeStatus;
import br.com.muxe.minigame.duels.challenge.Challenges;
import br.com.muxe.minigame.duels.challenge.DuelChallengePacket;
import br.com.muxe.minigame.duels.challenge.DuelChallengeReply;
import br.com.muxe.minigame.engine.mode.ModeNames;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public final class DuelChallenger implements Listener {

    public static final String GAME = "duels";
    public static final String ACCEPT_COMMAND = "/duel aceitar ";
    public static final String CHALLENGE_MENU = "all";

    private final MuxeCore core;
    private final MessageCatalog messages;
    private final MatchConnector connector;
    private final PlayMenus menus;
    private final ModeNames modeNames;
    private final Challenges challenges;
    private final Logger logger;

    public DuelChallenger(MuxeCore core, MessageCatalog messages, MatchConnector connector, PlayMenus menus, ModeNames modeNames, Logger logger) {
        this.core = core;
        this.messages = messages;
        this.connector = connector;
        this.menus = menus;
        this.modeNames = modeNames;
        this.challenges = new Challenges(core.clock());
        this.logger = logger;
    }

    public void start() {
        core.packetRegistry().register(DuelChallengePacket.TYPE).register(DuelChallengeReply.TYPE);
        core.packets().subscribe(DuelChallengePacket.TYPE, context -> CompletableFuture.supplyAsync(() -> deliver(context.packet()), core.mainThread())
            .thenAccept(status -> context.reply(new DuelChallengeReply(status)))
            .exceptionally(error -> {
                logger.log(Level.WARNING, "Could not deliver a duel challenge to " + context.packet().target(), error);
                context.reply(new DuelChallengeReply(ChallengeStatus.NOT_FOUND));
                return null;
            }));
    }

    public void challenge(Player challenger, String target) {
        if (target.equalsIgnoreCase(challenger.getName())) {
            challenger.sendMessage(messages.get(challenger, "duel-self"));
            return;
        }
        core.packets().request(PacketTarget.proxy(), new PlayerLocateRequest(target), PlayerLocateResponse.class, core.requestTimeout())
            .whenCompleteAsync((located, error) -> {
                if (!challenger.isOnline()) {
                    return;
                }
                if (error != null || !located.online() || located.serverId() == null) {
                    challenger.sendMessage(messages.get(challenger, "duel-offline", "player", target));
                    return;
                }
                if (!inDuelsLobby(located.serverId())) {
                    challenger.sendMessage(messages.get(challenger, "duel-not-in-lobby", "player", located.username()));
                    return;
                }
                menus.openChallenge(challenger, GAME, CHALLENGE_MENU, (player, mode, arena) -> {
                    player.closeInventory();
                    send(player, located.username(), located.serverId(), mode, arena.orElse(""));
                });
            }, core.mainThread());
    }

    public void accept(Player target, String challengerName) {
        Optional<Challenge> challenge = challenges.accept(target.getUniqueId(), challengerName);
        if (challenge.isEmpty()) {
            target.sendMessage(messages.get(target, "duel-no-challenge", "player", challengerName));
            return;
        }
        Challenge accepted = challenge.get();
        Optional<String> server = ChallengeRooms.server(connector.directory().alive(), accepted.mode());
        if (server.isEmpty()) {
            target.sendMessage(messages.get(target, "duel-unavailable"));
            return;
        }
        CreateCustomRoomRequest request = new CreateCustomRoomRequest(accepted.challenger(), accepted.challengerName(), GAME, accepted.mode(),
            accepted.wantedArena().map(List::of).orElse(List.of()), RoomOptions.EMPTY, List.of(target.getUniqueId()));
        core.packets().request(PacketTarget.server(server.get()), request, CreateCustomRoomReply.class, core.requestTimeout())
            .whenCompleteAsync((reply, error) -> {
                if (!target.isOnline()) {
                    return;
                }
                if (error != null || reply == null || !reply.accepted()) {
                    target.sendMessage(messages.get(target, "duel-unavailable"));
                    return;
                }
                target.sendMessage(messages.get(target, "duel-accepted", "player", accepted.challengerName()));
                connect(accepted.challenger(), server.get());
                connect(target.getUniqueId(), server.get());
            }, core.mainThread());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        challenges.forget(event.getPlayer().getUniqueId());
    }

    private void send(Player challenger, String target, String serverId, String mode, String arena) {
        DuelChallengePacket packet = new DuelChallengePacket(challenger.getUniqueId(), challenger.getName(), target, mode, arena);
        if (serverId.equals(core.identity().id())) {
            answer(challenger, target, mode, deliver(packet));
            return;
        }
        core.packets().request(PacketTarget.server(serverId), packet, DuelChallengeReply.class, core.requestTimeout())
            .whenCompleteAsync((reply, error) -> {
                if (challenger.isOnline()) {
                    answer(challenger, target, mode, error != null || reply == null ? ChallengeStatus.NOT_FOUND : reply.status());
                }
            }, core.mainThread());
    }

    private void answer(Player challenger, String target, String mode, ChallengeStatus status) {
        if (status == ChallengeStatus.DELIVERED) {
            challenger.sendMessage(messages.get(challenger, "duel-sent", "player", target, "mode", modeNames.in(messages.language(challenger), mode)));
        } else {
            challenger.sendMessage(messages.get(challenger, "duel-offline", "player", target));
        }
    }

    private ChallengeStatus deliver(DuelChallengePacket packet) {
        Player target = Bukkit.getPlayerExact(packet.target());
        if (target == null) {
            return ChallengeStatus.NOT_FOUND;
        }
        challenges.receive(target.getUniqueId(), new Challenge(packet.challenger(), packet.challengerName(), packet.mode(), packet.arena(), core.clock().instant()));
        String mode = modeNames.in(messages.language(target), packet.mode());
        messages.lines(target, "duel-received", "player", packet.challengerName(), "mode", mode).forEach(target::sendMessage);
        ClickableText.send(target, ChatButton.run(messages.get(target, "duel-accept-button"), ACCEPT_COMMAND + packet.challengerName(),
            messages.get(target, "duel-accept-hover", "player", packet.challengerName())));
        return ChallengeStatus.DELIVERED;
    }

    private boolean inDuelsLobby(String serverId) {
        return serverId.equals(core.identity().id())
            || core.servers().find(serverId).map(ServerStatus::identity).map(identity -> identity.group().equals(core.identity().group())).orElse(false);
    }

    private void connect(UUID player, String serverId) {
        core.network().connectToServer(player, serverId).exceptionally(failure -> null);
    }
}

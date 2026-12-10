package br.com.muxe.core.bukkit.bootstrap;

import br.com.muxe.core.bukkit.api.MuxeCore;
import br.com.muxe.core.bukkit.buildmode.BuildMode;
import br.com.muxe.core.bukkit.combat.knockback.KnockbackService;
import br.com.muxe.core.bukkit.customroom.CustomRoomKit;
import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.bukkit.language.PlayerLanguages;
import br.com.muxe.core.bukkit.menu.button.GameMenus;
import br.com.muxe.core.bukkit.network.NetworkGateway;
import br.com.muxe.core.bukkit.npc.NpcDirectory;
import br.com.muxe.core.bukkit.party.Parties;
import br.com.muxe.core.bukkit.permission.PermissionService;
import br.com.muxe.core.bukkit.permission.display.NameTags;
import br.com.muxe.core.bukkit.play.PlayNetwork;
import br.com.muxe.core.bukkit.preference.PreferenceService;
import br.com.muxe.core.bukkit.scheduledgame.ScheduledGames;
import br.com.muxe.core.bukkit.scheduledgame.ScheduledPlay;
import br.com.muxe.core.bukkit.scoreboard.SidebarOverrides;
import br.com.muxe.core.bukkit.spectate.SpectateService;
import br.com.muxe.core.bukkit.stats.StatsMenus;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.core.common.cqrs.command.CommandBus;
import br.com.muxe.core.common.cqrs.query.QueryBus;
import br.com.muxe.core.common.messaging.bus.PacketBus;
import br.com.muxe.core.common.messaging.packet.PacketRegistry;
import br.com.muxe.core.common.metrics.MetricRegistry;
import br.com.muxe.core.common.mission.domain.MissionGames;
import br.com.muxe.core.common.persistence.migration.MigrationRunner;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.core.common.runtime.CoreRuntime;
import br.com.muxe.core.common.server.ServerIdentity;
import br.com.muxe.core.common.server.directory.ServerDirectory;
import br.com.muxe.core.common.store.ExpiringStore;
import java.time.Clock;
import java.time.Duration;
import java.util.concurrent.Executor;

final class BukkitMuxeCore implements MuxeCore {

    private final CoreRuntime runtime;
    private final Executor mainThread;
    private final NetworkGateway network;
    private final MessageCatalog messages;
    private final PlayerLanguages languages;
    private final LocalizedConfig texts;
    private final BuildMode buildMode;
    private final PermissionService permissions;
    private final Parties parties;
    private final KnockbackService knockback;
    private CustomRoomKit customRooms;
    private ScheduledGames scheduledGames;
    private StatsMenus statistics;
    private SpectateService spectating;
    private PreferenceService preferences;
    private ScheduledPlay scheduledPlay;
    private final NameTags nameTags = new NameTags();
    private final SidebarOverrides sidebars = new SidebarOverrides();
    private final NpcDirectory npcDirectory = new NpcDirectory();
    private final GameMenus gameMenus = new GameMenus();
    private final PlayNetwork play;

    BukkitMuxeCore(CoreRuntime runtime, Executor mainThread, NetworkGateway network, MessageCatalog messages, PlayerLanguages languages, LocalizedConfig texts,
                  BuildMode buildMode, PermissionService permissions, Parties parties, KnockbackService knockback) {
        this.runtime = runtime;
        this.mainThread = mainThread;
        this.network = network;
        this.messages = messages;
        this.languages = languages;
        this.texts = texts;
        this.buildMode = buildMode;
        this.permissions = permissions;
        this.parties = parties;
        this.knockback = knockback;
        this.play = new PlayNetwork(this, messages,
            (player, game, mode) -> texts.in(messages.language(player)).getString("play.games." + game + ".modes." + mode + ".name", mode));
    }

    @Override
    public PlayerLanguages languages() {
        return languages;
    }

    @Override
    public LocalizedConfig texts() {
        return texts;
    }

    @Override
    public Parties parties() {
        return parties;
    }

    @Override
    public KnockbackService knockback() {
        return knockback;
    }

    @Override
    public CustomRoomKit customRooms() {
        return customRooms;
    }

    void customRooms(CustomRoomKit kit) {
        this.customRooms = kit;
    }

    @Override
    public ScheduledGames scheduledGames() {
        return scheduledGames;
    }

    @Override
    public ScheduledPlay scheduledPlay() {
        return scheduledPlay;
    }

    @Override
    public StatsMenus statistics() {
        return statistics;
    }

    @Override
    public PreferenceService preferences() {
        return preferences;
    }

    void preferences(PreferenceService service) {
        this.preferences = service;
    }

    @Override
    public SpectateService spectating() {
        return spectating;
    }

    void spectating(SpectateService service) {
        this.spectating = service;
    }

    void statistics(StatsMenus menus) {
        this.statistics = menus;
    }

    void scheduledGames(ScheduledGames games, ScheduledPlay play) {
        this.scheduledGames = games;
        this.scheduledPlay = play;
    }

    @Override
    public NameTags nameTags() {
        return nameTags;
    }

    @Override
    public MissionGames missions() {
        return runtime.missions();
    }

    @Override
    public SidebarOverrides sidebars() {
        return sidebars;
    }

    @Override
    public NpcDirectory npcDirectory() {
        return npcDirectory;
    }

    @Override
    public PlayNetwork play() {
        return play;
    }

    @Override
    public GameMenus gameMenus() {
        return gameMenus;
    }

    @Override
    public PermissionService permissions() {
        return permissions;
    }

    @Override
    public BuildMode buildMode() {
        return buildMode;
    }

    @Override
    public ServerIdentity identity() {
        return runtime.identity();
    }

    @Override
    public PacketBus packets() {
        return runtime.packets();
    }

    @Override
    public PacketRegistry packetRegistry() {
        return runtime.packetRegistry();
    }

    @Override
    public Duration requestTimeout() {
        return runtime.settings().messaging().requestTimeout();
    }

    @Override
    public CommandBus commands() {
        return runtime.commands();
    }

    @Override
    public QueryBus queries() {
        return runtime.queries();
    }

    @Override
    public Transactions transactions() {
        return runtime.transactions();
    }

    @Override
    public MigrationRunner migrations() {
        return runtime.migrations();
    }

    @Override
    public ExpiringStore store() {
        return runtime.store();
    }

    @Override
    public MetricRegistry metrics() {
        return runtime.metrics();
    }

    @Override
    public ServerDirectory servers() {
        return runtime.directory();
    }

    @Override
    public NetworkGateway network() {
        return network;
    }

    @Override
    public Executor mainThread() {
        return mainThread;
    }

    @Override
    public Executor async() {
        return runtime.executors().io();
    }

    @Override
    public Clock clock() {
        return runtime.clock();
    }

    @Override
    public MessageCatalog messages() {
        return messages;
    }
}

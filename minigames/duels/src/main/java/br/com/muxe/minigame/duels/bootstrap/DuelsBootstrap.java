package br.com.muxe.minigame.duels.bootstrap;

import br.com.muxe.core.bukkit.api.MuxeCore;
import br.com.muxe.core.bukkit.command.framework.Commands;
import br.com.muxe.core.bukkit.config.PluginConfig;
import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.bukkit.mission.config.MissionConfig;
import br.com.muxe.core.bukkit.nms.PlayerPing;
import br.com.muxe.core.bukkit.stats.LevelBadges;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.core.common.combat.knockback.KnockbackProfile;
import br.com.muxe.core.common.language.domain.Localized;
import br.com.muxe.minigame.api.arena.ArenaSchema;
import br.com.muxe.minigame.api.bootstrap.MatchServer;
import br.com.muxe.minigame.api.bootstrap.MinigameBootstrap;
import br.com.muxe.minigame.api.cosmetic.trail.TrailTask;
import br.com.muxe.core.bukkit.play.matchmaking.MatchConnector;
import br.com.muxe.core.bukkit.play.matchmaking.PingWindow;
import br.com.muxe.minigame.api.matchmaking.ScheduledJoins;
import br.com.muxe.minigame.api.runtime.MatchService;
import br.com.muxe.minigame.api.settings.KnockbackChoice;
import br.com.muxe.minigame.duels.arena.DuelsArena;
import br.com.muxe.minigame.duels.arena.DuelsSchema;
import br.com.muxe.minigame.duels.command.DuelsCommand;
import br.com.muxe.minigame.duels.cosmetic.DuelsCosmetics;
import br.com.muxe.minigame.duels.kit.Kits;
import br.com.muxe.minigame.duels.listener.DuelsHandlers;
import br.com.muxe.minigame.duels.listener.DuelsListener;
import br.com.muxe.minigame.duels.lobby.menu.DuelsLobbyMenus;
import br.com.muxe.minigame.duels.lobby.menu.LobbyMenuSettings;
import br.com.muxe.minigame.duels.match.DuelGame;
import br.com.muxe.minigame.duels.match.DuelMatch;
import br.com.muxe.minigame.duels.match.DuelServices;
import br.com.muxe.minigame.duels.match.DuelsRoomSchema;
import br.com.muxe.minigame.duels.match.PlayAgainMaps;
import br.com.muxe.minigame.duels.mission.DuelsGoal;
import br.com.muxe.minigame.duels.mission.DuelsMissionRewards;
import br.com.muxe.minigame.duels.mission.MissionModesFilter;
import br.com.muxe.minigame.duels.mission.MissionTemplates;
import br.com.muxe.minigame.duels.mode.DuelModes;
import br.com.muxe.minigame.duels.preferences.MatchPreferences;
import br.com.muxe.minigame.duels.preferences.PreferencesModule;
import br.com.muxe.minigame.duels.preferences.domain.DuelPreferences;
import br.com.muxe.minigame.duels.preferences.infrastructure.postgres.PostgresDuelPreferencesRepository;
import br.com.muxe.minigame.duels.profile.PlayerProfiles;
import br.com.muxe.minigame.duels.settings.DuelSettings;
import br.com.muxe.minigame.duels.settings.Objectives;
import br.com.muxe.minigame.duels.stats.StatsModule;
import br.com.muxe.minigame.duels.stats.infrastructure.postgres.PostgresDuelsStatsRepository;
import br.com.muxe.minigame.engine.MinigameEngine;
import br.com.muxe.minigame.engine.mode.GameMode;
import br.com.muxe.minigame.engine.mode.GameModeLoader;
import br.com.muxe.minigame.engine.mode.ModeNames;
import br.com.muxe.minigame.engine.setup.session.SetupMessages;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Function;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class DuelsBootstrap {

    public static final String GAME = DuelMatch.GAME;
    public static final ZoneId STATS_ZONE = ZoneId.of("America/Sao_Paulo");

    private final JavaPlugin plugin;
    private MinigameBootstrap minigame;
    private Runnable stopLobby = () -> {
    };
    private DuelsCosmetics cosmetics;
    private TrailTask trails;

    public DuelsBootstrap(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public MinigameEngine enable() {
        FileConfiguration config = PluginConfig.load(plugin);
        LocalizedConfig texts = LocalizedConfig.load(plugin);
        MuxeCore core = MuxeCore.get();
        MessageCatalog messages = SetupMessages.withOverrides(core.messages().merge(MessageCatalog.from(texts, "messages")));
        List<GameMode> modes = GameModeLoader.modes(texts);
        DuelModes duels = DuelModes.from(config);
        Localized<DuelModes> names = texts.map(DuelModes::from);
        ArenaSchema schema = DuelsSchema.from(modes, section(config, "modes"), duels);
        Commands commands = Commands.of(plugin, messages);
        minigame = new MinigameBootstrap(plugin, core, GAME, modes, messages, commands, texts);
        boolean lobby = minigame.isLobby();
        plugin.getLogger().info("Schema '" + GAME + "' at version " + core.migrations().migrate(GAME, plugin.getClass().getClassLoader()).schemaVersion());
        StatsModule.register(core.commands(), core.queries(), core.transactions(), core.clock(), STATS_ZONE);
        PreferencesModule.register(core.commands(), core.queries(), core.transactions(), core.clock());
        PlayerProfiles profiles = new PlayerProfiles(core, plugin.getLogger());
        Localized<MissionConfig> missions = texts.map(root -> MissionConfig.from(MissionTemplates.expand(root), DuelsGoal::find));
        core.missions().register(GAME, missions.standard().catalog(), new DuelsMissionRewards(new PostgresDuelsStatsRepository(), STATS_ZONE),
            new MissionModesFilter(new PostgresDuelPreferencesRepository(), core.transactions(), profiles::loaded));
        plugin.getServer().getPluginManager().registerEvents(profiles, plugin);
        plugin.getServer().getOnlinePlayers().forEach(player -> profiles.load(player.getUniqueId()));
        cosmetics = DuelsCosmetics.start(plugin, core, GAME, texts, messages, lobby, minigame.endTitles());
        Optional<PlayerPing> pings = PlayerPing.resolve();
        Function<Player, Optional<PingWindow>> windows = player -> MatchPreferences.pingWindow(preferencesOf(profiles, player),
            pings.map(found -> found.of(player)).orElse(OptionalInt.empty()));
        if (lobby) {
            MatchConnector connector = minigame.connector();
            connector.matchPingsWith(windows);
            ScheduledJoins.register(plugin, core, GAME, connector, true);
            minigame.setup(schema);
            DuelsLobby lobbyFeatures = DuelsLobby.start(plugin, core, texts, messages, names, connector, profiles, commands, cosmetics);
            stopLobby = lobbyFeatures::stop;
            plugin.getLogger().info("Duels ready in lobby mode");
            return minigame.engine();
        }

        LevelBadges badges = LevelBadges.from(config.getConfigurationSection("levels"));
        DuelServices services = new DuelServices(plugin, core, duels, names, Kits.from(config.getConfigurationSection("kits")), messages,
            texts.map(root -> Objectives.from(root.getConfigurationSection("scoreboard.objectives"))), DuelSettings.from(config), profiles, badges, missions,
            player -> pings.map(found -> found.of(player)).orElse(OptionalInt.empty()));
        MatchServer<DuelsArena, DuelMatch> server = minigame.matches(new DuelGame(services), cosmetics.events());
        MatchService<DuelsArena, DuelMatch> rooms = server.service();
        trails = TrailTask.start(plugin, rooms, cosmetics.trails(), viewer -> preferencesOf(profiles, viewer).projectileTrails());
        KnockbackChoice knockback = KnockbackChoice.from(config.getConfigurationSection("knockback"));
        Map<String, KnockbackProfile> modeKnockback = new LinkedHashMap<>();
        minigame.engine().modes().keySet().forEach(mode -> knockback.profile(mode, core.knockback().profiles()).ifPresent(profile -> modeKnockback.put(mode, profile)));
        KnockbackProfile standardKnockback = knockback.fallback().flatMap(core.knockback().profiles()::named).orElse(KnockbackProfile.VANILLA);
        String roomSchema = DuelsRoomSchema.build(texts, standardKnockback, modeKnockback);
        server.customRooms(() -> roomSchema);
        server.spectators().allowWhen(player -> profiles.loaded(player).map(DuelPreferences::spectators).orElse(true));
        MatchConnector again = server.playAgainConnector();
        again.matchPingsWith(windows);
        PlayAgainMaps maps = new PlayAgainMaps(texts.map(root -> LobbyMenuSettings.from(section(root, "lobby.menus"))), again, ModeNames.from(texts), messages);
        ScheduledJoins.register(plugin, core, GAME, again, false);
        server.listen(new DuelsHandlers(plugin, rooms, messages, (player, mode) -> {
            if (MatchPreferences.choosesMapAgain(preferencesOf(profiles, player), player.hasPermission(DuelsLobbyMenus.MAP_PERMISSION),
                again.directory().arenas(mode).size())) {
                maps.open(player, mode, 0);
            } else {
                again.join(player, mode, Optional.empty());
            }
        }));
        plugin.getServer().getPluginManager().registerEvents(new DuelsListener(rooms), plugin);
        commands.register(new DuelsCommand(rooms, messages));
        plugin.getLogger().info("Duels ready with modes " + minigame.engine().modes().keySet());
        return minigame.engine();
    }

    public void disable() {
        stopLobby.run();
        if (trails != null) {
            trails.stop();
        }
        if (cosmetics != null) {
            cosmetics.stop();
        }
        if (minigame != null) {
            minigame.stopSetup();
            minigame.stopMatches();
        }
    }

    private static DuelPreferences preferencesOf(PlayerProfiles profiles, Player player) {
        return profiles.loaded(player.getUniqueId()).orElse(DuelPreferences.DEFAULTS);
    }

    private static ConfigurationSection section(ConfigurationSection parent, String path) {
        return Objects.requireNonNull(parent.getConfigurationSection(path), "Missing configuration section " + path);
    }
}

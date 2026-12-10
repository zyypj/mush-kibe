package br.com.muxe.minigame.duels.bootstrap;

import br.com.muxe.core.bukkit.api.MuxeCore;
import br.com.muxe.core.bukkit.command.framework.Commands;
import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.bukkit.mission.config.MissionConfig;
import br.com.muxe.core.bukkit.mission.menu.MissionMenus;
import br.com.muxe.core.bukkit.network.GameConnector;
import br.com.muxe.core.bukkit.npc.NpcLabelLayout;
import br.com.muxe.core.bukkit.stats.LevelBadges;
import br.com.muxe.core.bukkit.stats.Target;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.core.common.language.domain.Localized;
import br.com.muxe.core.common.mission.MissionModule;
import br.com.muxe.minigame.api.lobby.LobbyMenuItem;
import br.com.muxe.minigame.api.lobby.npc.LobbyNpc;
import br.com.muxe.minigame.api.lobby.npc.LobbyNpcs;
import br.com.muxe.minigame.api.lobby.npc.PersonalNpc;
import br.com.muxe.minigame.api.lobby.top.TagColors;
import br.com.muxe.minigame.api.lobby.top.TopBoardSettings;
import br.com.muxe.minigame.api.lobby.top.TopBoards;
import br.com.muxe.minigame.api.lobby.top.TopData;
import br.com.muxe.minigame.api.lobby.top.TopSelectorSettings;
import br.com.muxe.minigame.api.lobby.top.TopTexts;
import br.com.muxe.core.bukkit.play.matchmaking.MatchConnector;
import br.com.muxe.minigame.duels.command.DuelCommand;
import br.com.muxe.minigame.duels.cosmetic.DuelsCosmetics;
import br.com.muxe.minigame.duels.kit.Kit;
import br.com.muxe.minigame.duels.kit.Kits;
import br.com.muxe.minigame.duels.lobby.DuelStatsCache;
import br.com.muxe.minigame.duels.lobby.DuelsTops;
import br.com.muxe.minigame.duels.lobby.LevelChat;
import br.com.muxe.minigame.duels.lobby.LobbyScoreboardSettings;
import br.com.muxe.minigame.duels.lobby.LobbySidebar;
import br.com.muxe.minigame.duels.lobby.TopModes;
import br.com.muxe.minigame.duels.lobby.challenge.DuelChallenger;
import br.com.muxe.minigame.duels.lobby.kit.KitEditor;
import br.com.muxe.minigame.duels.lobby.kit.KitEditorSettings;
import br.com.muxe.minigame.duels.lobby.menu.DuelsLobbyMenus;
import br.com.muxe.minigame.duels.lobby.menu.DuelsMenuSettings;
import br.com.muxe.minigame.duels.lobby.menu.DuelsMenus;
import br.com.muxe.minigame.duels.lobby.menu.LobbyMenuSettings;
import br.com.muxe.minigame.duels.lobby.mission.DuelsMissionMenus;
import br.com.muxe.minigame.duels.lobby.mission.MissionFilterSettings;
import br.com.muxe.minigame.duels.lobby.npc.DuelsNpcAction;
import br.com.muxe.minigame.duels.lobby.npc.StatsNpcSettings;
import br.com.muxe.minigame.duels.mission.DuelsGoal;
import br.com.muxe.minigame.duels.mission.MissionTemplates;
import br.com.muxe.minigame.duels.mode.DuelModes;
import br.com.muxe.minigame.duels.mode.FamilyRules;
import br.com.muxe.minigame.duels.profile.PlayerProfiles;
import br.com.muxe.minigame.engine.mode.ModeNames;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class DuelsLobby {

    public static final Duration TOP_MAX_AGE = Duration.ofSeconds(60);

    private final MuxeCore core;
    private final LobbyNpcs npcs;
    private final TopBoards boards;

    private DuelsLobby(MuxeCore core, LobbyNpcs npcs, TopBoards boards) {
        this.core = core;
        this.npcs = npcs;
        this.boards = boards;
    }

    public static DuelsLobby start(JavaPlugin plugin, MuxeCore core, LocalizedConfig texts, MessageCatalog messages, Localized<DuelModes> modes,
                                   MatchConnector connector, PlayerProfiles profiles, Commands commands, DuelsCosmetics cosmetics) {
        DuelStatsCache stats = new DuelStatsCache(plugin, core);
        stats.start();
        List<String> families = modes.standard().families().stream().map(FamilyRules::id).toList();
        ConfigurationSection lobby = section(texts.standard(), "lobby");
        LevelBadges badges = LevelBadges.from(section(texts.standard(), "levels"));
        plugin.getServer().getPluginManager().registerEvents(new LevelChat(stats, profiles, badges, families), plugin);
        TopData tops = new TopData(plugin, core, DuelsTops.source(core), TOP_MAX_AGE);
        TagColors colors = new TagColors(core);
        Kits kits = Kits.from(texts.standard().getConfigurationSection("kits"));
        KitEditor kitEditor = new KitEditor(texts.map(root -> KitEditorSettings.from(section(root, "lobby.kit-editor"))), kits, profiles, messages);
        plugin.getServer().getPluginManager().registerEvents(kitEditor, plugin);
        DuelsLobbyMenus menus = new DuelsLobbyMenus(texts.map(root -> LobbyMenuSettings.from(section(root, "lobby.menus"))), modes, ModeNames.from(texts), connector,
            tops, colors, messages, new GameConnector(core.servers(), core.network(), core.mainThread(), messages),
            (player, family, backTitle, back) -> kitEditor.edit(player, kitOf(modes.standard(), kits, family), backTitle, back));
        DuelChallenger challenger = new DuelChallenger(core, messages, connector, menus, ModeNames.from(texts), plugin.getLogger());
        challenger.start();
        plugin.getServer().getPluginManager().registerEvents(challenger, plugin);
        commands.register(new DuelCommand(challenger));
        Localized<DuelsMenuSettings> menuSettings = texts.map(root -> DuelsMenuSettings.from(section(root, "lobby")));
        Localized<MissionConfig> missionConfigs = texts.map(root -> MissionConfig.from(MissionTemplates.expand(root), DuelsGoal::find));
        DuelsMissionMenus missions = new DuelsMissionMenus(new MissionMenus(DuelsBootstrap.GAME, missionConfigs, core.languages(), core.queries(),
            core.mainThread(), core.clock(), MissionModule.ZONE, plugin.getLogger()), texts.map(root -> MissionFilterSettings.from(section(root, "missions.filter"))),
            menuSettings, modes, profiles, messages);
        DuelsMenus duelsMenus = new DuelsMenus(menuSettings, modes, badges, stats, profiles, core.commands(),
            core.mainThread(), messages, plugin.getLogger(), new DuelsMenus.Links(
                (player, back) -> missions.open(player, Optional.of(back)),
                cosmetics::open,
                kitEditor::openList));
        LobbyMenuItem menuItem = new LobbyMenuItem(plugin, duelsMenus.menuItem(), core.languages(), duelsMenus::open);
        plugin.getServer().getPluginManager().registerEvents(menuItem, plugin);
        core.buildMode().addHook(menuItem);
        plugin.getServer().getOnlinePlayers().forEach(menuItem::give);
        core.languages().onChange(player -> {
            if (!core.buildMode().isBuilding(player)) {
                menuItem.give(player);
            }
        });
        NpcLabelLayout labels = NpcLabelLayout.from(lobby.getConfigurationSection("npc-labels"));
        Localized<StatsNpcSettings> statsNpc = texts.map(root -> StatsNpcSettings.from(root.getConfigurationSection("lobby.stats-npc")));
        PersonalNpc personal = new PersonalNpc(statsNpc.standard().spot(), labels, (owner, language) -> statsNpc.in(language).lines());
        LobbyNpcs npcs = new LobbyNpcs(plugin, texts.map(root -> LobbyNpc.from(section(root, "lobby.npcs"))), labels,
            lobby.getStringList("blink-colors"), Optional.of(personal), core.languages(), connector.directory(),
            (player, action) -> act(player, action, menus, viewer -> missions.open(viewer, Optional.empty()),
                viewer -> core.statistics().openDuels(viewer, new Target(viewer.getUniqueId(), viewer.getName(), true), Optional.empty())));
        npcs.start();
        core.gameMenus().provide(DuelsBootstrap.GAME, (player, family) -> {
            if (!menus.hasFamily(family)) {
                return false;
            }
            menus.openFamily(player, family, false);
            return true;
        });
        Localized<TopTexts> topTexts = texts.map(root -> TopTexts.from(section(root, "lobby.tops")));
        List<String> topOrder = section(texts.standard(), "lobby.tops").getStringList("mode-order");
        TopBoards boards = new TopBoards(plugin, texts.map(root -> TopBoardSettings.from(section(root, "lobby.tops.boards"))), topTexts, tops, colors,
            DuelsTops.levels(badges), (language, family) -> familyName(modes, language, family).toUpperCase(Locale.ROOT),
            (player, current, chosen) -> chosen.accept(TopModes.next(topOrder, current)),
            texts.map(root -> TopSelectorSettings.from(root.getConfigurationSection("lobby.tops.selector"))), topOrder, topOrder.getFirst(),
            (language, family) -> familyName(modes, language, family), core.languages());
        boards.start();
        core.languages().onChange(boards::refresh);
        Localized<LobbyScoreboardSettings> scoreboards = texts.map(root -> LobbyScoreboardSettings.from(section(root, "lobby.scoreboard")));
        core.sidebars().provide(player -> {
            Language language = core.languages().of(player);
            return Optional.of(LobbySidebar.content(scoreboards.in(language), stats.of(player.getUniqueId()), families,
                family -> familyName(modes, language, family), badges::of, core.servers().gamePlayers(DuelsBootstrap.GAME)));
        });
        return new DuelsLobby(core, npcs, boards);
    }

    public void stop() {
        core.gameMenus().clear(DuelsBootstrap.GAME);
        core.sidebars().clear();
        npcs.stop();
        boards.stop();
    }

    static String kitOf(DuelModes modes, Kits kits, String family) {
        if (kits.kit(family).filter(Kit::editable).isPresent()) {
            return family;
        }
        return modes.modesOf(family).stream().map(DuelModes.DuelMode::kit).filter(kit -> kits.kit(kit).filter(Kit::editable).isPresent())
            .findFirst().orElse(family);
    }

    private static String familyName(Localized<DuelModes> modes, Language language, String family) {
        return modes.in(language).family(family).map(FamilyRules::name).orElse(family);
    }

    static void act(Player player, String action, DuelsLobbyMenus menus, Consumer<Player> missions, Consumer<Player> statistics) {
        switch (DuelsNpcAction.of(action, menus::hasFamily)) {
            case ALL_MODES -> menus.openAll(player);
            case MISSIONS -> missions.accept(player);
            case STATISTICS -> statistics.accept(player);
            case FAMILY -> menus.openFamily(player, action, false);
            case NONE -> {
            }
        }
    }

    private static ConfigurationSection section(ConfigurationSection parent, String path) {
        return Objects.requireNonNull(parent.getConfigurationSection(path), "Missing configuration section " + parent.getCurrentPath() + "." + path);
    }
}

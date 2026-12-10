package br.com.muxe.core.bukkit.bootstrap;

import br.com.muxe.core.bukkit.api.MuxeCore;
import br.com.muxe.core.bukkit.collectible.CollectiblesMenu;
import br.com.muxe.core.bukkit.collectible.CollectiblesSettings;
import br.com.muxe.core.bukkit.command.framework.Commands;
import br.com.muxe.core.bukkit.hotbar.Hotbar;
import br.com.muxe.core.bukkit.hotbar.HotbarActions;
import br.com.muxe.core.bukkit.hotbar.HotbarBuildHook;
import br.com.muxe.core.bukkit.hotbar.HotbarListener;
import br.com.muxe.core.bukkit.hotbar.HotbarSettings;
import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.bukkit.language.PlayerLanguages;
import br.com.muxe.core.bukkit.menu.button.ButtonActions;
import br.com.muxe.core.bukkit.nms.PacketTitleLines;
import br.com.muxe.core.bukkit.nms.PlayerPing;
import br.com.muxe.core.bukkit.playtime.PlaytimeTracker;
import br.com.muxe.core.bukkit.preference.PreferencesMenu;
import br.com.muxe.core.bukkit.profile.ProfileMenu;
import br.com.muxe.core.bukkit.profile.ProfileSettings;
import br.com.muxe.core.bukkit.selector.game.GameSelectorMenu;
import br.com.muxe.core.bukkit.selector.game.GameSelectorSettings;
import br.com.muxe.core.bukkit.selector.lobby.LobbySelectorMenu;
import br.com.muxe.core.bukkit.selector.lobby.LobbySelectorSettings;
import br.com.muxe.core.bukkit.stats.Target;
import br.com.muxe.core.bukkit.title.TitleMenus;
import br.com.muxe.core.bukkit.title.TitleService;
import br.com.muxe.core.bukkit.title.TitleSettings;
import br.com.muxe.core.bukkit.ultraplus.UltraPlusMenus;
import br.com.muxe.core.bukkit.visibility.VisibilityService;
import br.com.muxe.core.common.language.domain.Localized;
import br.com.muxe.core.common.visibility.domain.FriendDirectory;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

final class HotbarFeatures {

    private static final String HOTBAR_SECTION = "hotbar";

    private HotbarFeatures() {
    }

    static void start(JavaPlugin plugin, MuxeCore core, FileConfiguration config, PlacedFeatures placed, Commands commands, PreferencesMenu preferences,
                      UltraPlusMenus ultraPlus, PlaytimeTracker playtime) {
        if (!config.isSet(HOTBAR_SECTION)) {
            plugin.getLogger().warning("The hotbar is off: config.yml has no '" + HOTBAR_SECTION + "' section");
            return;
        }
        LocalizedConfig texts = core.texts();
        Localized<HotbarSettings> settings = texts.map(root -> HotbarSettings.from(section(root, HOTBAR_SECTION)));
        if (!settings.standard().appliesTo(core.identity().kind())) {
            return;
        }
        PlayerLanguages languages = core.languages();
        ButtonActions buttons = new ButtonActions(placed.games(), placed.shopAccess(), core.play().menus()::open);
        GameSelectorMenu games = new GameSelectorMenu(texts.map(root -> GameSelectorSettings.from(section(root, "menus.game-selector"))), buttons, languages);
        CustomRoomFeatures.lobby(plugin, core, commands, games::open, player -> placed.shopAccess().open(player, CustomRoomFeatures.SHOP_CATEGORY));
        ProfileMenu profile = new ProfileMenu(texts.map(root -> ProfileSettings.from(section(root, "menus.profile"))), languages, buttons, core.queries(), core.permissions(),
            core.mainThread(), plugin.getLogger(), Map.of(
                ProfileMenu.STATISTICS, (player, back) -> core.statistics().openHub(player, new Target(player.getUniqueId(), player.getName(), true), Optional.of(back)),
                ProfileMenu.PREFERENCES, (player, back) -> preferences.open(player, Optional.of(back)),
                ProfileMenu.EMBLEMS, (player, back) -> ultraPlus.openEmblems(player, Optional.of(back)),
                ProfileMenu.ULTRA_PLUS, (player, back) -> ultraPlus.openMain(player, Optional.of(back))));
        LobbySelectorMenu lobbies = new LobbySelectorMenu(core, texts.map(root -> LobbySelectorSettings.from(section(root, "menus.lobby-selector"), core.identity().group())),
            core.messages());

        Hotbar hotbar = new Hotbar(settings, languages);
        VisibilityService visibility = new VisibilityService(core, FriendDirectory.NONE, hotbar, core.messages(), plugin.getLogger());
        TitleService titles = new TitleService(texts.map(TitleSettings::from), core.messages(), core.commands(), core.queries(), core.mainThread(), core.preferences(),
            core.permissions(), playtime, PlayerPing.resolve(), new PacketTitleLines(plugin.getServer()), plugin.getServer(), plugin.getLogger());
        plugin.getServer().getPluginManager().registerEvents(titles, plugin);
        plugin.getServer().getScheduler().runTaskTimer(plugin, titles, 1L, 1L);
        CollectiblesMenu collectibles = new CollectiblesMenu(texts.map(root -> CollectiblesSettings.from(section(root, CollectiblesSettings.SECTION))), titles,
            new TitleMenus(titles, core.messages()), core.messages());
        HotbarActions actions = new HotbarActions(games::open, profile::open, collectibles::open, visibility::toggle, lobbies::open);
        core.buildMode().addHook(new HotbarBuildHook(hotbar, visibility));
        plugin.getServer().getPluginManager().registerEvents(
            new HotbarListener(hotbar, actions, visibility, placed.spam(), core.buildMode(), core.messages()), plugin);
        languages.onChange(player -> {
            if (!core.buildMode().isBuilding(player)) {
                hotbar.refresh(player, visibility.of(player.getUniqueId()));
            }
        });
    }

    private static ConfigurationSection section(ConfigurationSection config, String path) {
        return Objects.requireNonNull(config.getConfigurationSection(path), "Missing configuration section " + path);
    }
}

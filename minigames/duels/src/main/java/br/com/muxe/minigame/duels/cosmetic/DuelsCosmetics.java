package br.com.muxe.minigame.duels.cosmetic;

import br.com.muxe.core.bukkit.api.MuxeCore;
import br.com.muxe.core.bukkit.config.edit.ConfigReloads;
import br.com.muxe.core.bukkit.language.LocalizedConfig;
import br.com.muxe.core.bukkit.text.Colors;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.core.common.language.domain.Localized;
import br.com.muxe.minigame.api.cosmetic.GameCosmetics;
import br.com.muxe.minigame.api.cosmetic.catalog.CosmeticKind;
import br.com.muxe.minigame.api.cosmetic.menu.CosmeticCategory;
import br.com.muxe.minigame.api.cosmetic.menu.CosmeticMenuSettings;
import br.com.muxe.minigame.api.cosmetic.menu.CosmeticMenus;
import br.com.muxe.minigame.api.cosmetic.trail.TrailCosmetics;
import br.com.muxe.minigame.api.runtime.MatchEvents;
import br.com.muxe.minigame.api.settings.MatchSounds;
import br.com.muxe.minigame.api.view.EndTitles;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class DuelsCosmetics {

    public static final List<CosmeticKind> KINDS = List.of(CosmeticKind.FINAL_KILL, CosmeticKind.VICTORY_EFFECT, CosmeticKind.PROJECTILE_TRAIL);
    public static final List<String> MENU_KEYS = KINDS.stream().map(CosmeticKind::key).toList();
    public static final String BASE_LIST = CosmeticKind.FINAL_KILL.key();

    private final GameCosmetics shared;
    private final CosmeticMenus menus;

    private DuelsCosmetics(GameCosmetics shared, CosmeticMenus menus) {
        this.shared = shared;
        this.menus = menus;
    }

    public static DuelsCosmetics start(JavaPlugin plugin, MuxeCore core, String game, LocalizedConfig texts, MessageCatalog messages, boolean lobby,
                                       EndTitles titles) {
        ConfigurationSection config = texts.standard();
        Localized<CosmeticMenuSettings> menuSettings = texts.map(root -> menuSettings(section(root, "cosmetics.menus")));
        GameCosmetics shared = GameCosmetics.start(new GameCosmetics.Setup(plugin, core, game, Set.copyOf(KINDS), config, messages, lobby, titles,
            new ConfigReloads(), MatchSounds.from(config.getConfigurationSection("sounds")).countdown(), player -> false, texts.map(root -> root),
            core.languages()));
        List<Localized<CosmeticCategory>> categories = new ArrayList<>();
        KINDS.forEach(kind -> shared.category(kind, menuSettings).ifPresent(categories::add));
        CosmeticMenus menus = new CosmeticMenus(menuSettings, Localized.of(language -> categories.stream().map(category -> category.in(language)).toList()),
            core.languages(), core.commands(), core.mainThread(), messages, plugin.getLogger(),
            player -> Colors.translate(core.permissions().display(player.getUniqueId()).color()) + player.getName());
        return new DuelsCosmetics(shared, menus);
    }

    public static CosmeticMenuSettings menuSettings(ConfigurationSection menus) {
        return CosmeticMenuSettings.from(menus, BASE_LIST, MENU_KEYS);
    }

    public MatchEvents events() {
        return shared;
    }

    public TrailCosmetics trails() {
        return shared.trails().orElseThrow();
    }

    public void open(Player player, Consumer<Player> back) {
        menus.openCategories(player, Optional.of(back));
    }

    public void stop() {
        shared.stop();
    }

    private static ConfigurationSection section(ConfigurationSection parent, String path) {
        return Objects.requireNonNull(parent.getConfigurationSection(path), "Missing configuration section " + path);
    }
}

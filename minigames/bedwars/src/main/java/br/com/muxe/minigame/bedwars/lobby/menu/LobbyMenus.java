package br.com.muxe.minigame.bedwars.lobby.menu;

import br.com.muxe.core.bukkit.api.MuxeCore;
import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.core.bukkit.menu.Menu;
import br.com.muxe.core.bukkit.stats.LevelBadges;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.core.common.language.domain.Localized;
import br.com.muxe.core.common.stats.domain.BedWarsLevels;
import br.com.muxe.minigame.api.arena.ArenaSchema;
import br.com.muxe.minigame.api.cosmetic.menu.MenuSlot;
import br.com.muxe.minigame.bedwars.lobby.LobbyLines;
import br.com.muxe.minigame.bedwars.stats.application.query.FindPlayerStatsQuery;
import br.com.muxe.minigame.bedwars.stats.domain.PlayerStats;
import br.com.muxe.minigame.engine.mode.ModeNames;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.bukkit.entity.Player;

public final class LobbyMenus {

    private final MuxeCore core;
    private final Localized<LobbyMenuSettings> settings;
    private final ArenaSchema schema;
    private final ModeNames modeNames;
    private final LevelBadges badges;
    private final MessageCatalog messages;

    public LobbyMenus(MuxeCore core, Localized<LobbyMenuSettings> settings, ArenaSchema schema, ModeNames modeNames, LevelBadges badges,
                      MessageCatalog messages) {
        this.core = core;
        this.settings = settings;
        this.schema = schema;
        this.modeNames = modeNames;
        this.badges = badges;
        this.messages = messages;
    }

    public String modeName(Language language, String mode) {
        return schema.modes().contains(mode) ? modeNames.in(language, mode) : mode;
    }

    public List<String> topModeOrder() {
        return List.copyOf(settings.standard().topModes().entries().keySet());
    }

    public String modeLabel(Language language, String mode) {
        if (schema.modes().contains(mode)) {
            return modeNames.in(language, mode);
        }
        return mode.isEmpty() ? mode : Character.toUpperCase(mode.charAt(0)) + mode.substring(1);
    }

    public String modeTitle(Language language, String mode) {
        LobbyMenuSettings.TopModeEntry entry = settings.in(language).topModes().entries().get(mode);
        return entry == null ? modeName(language, mode) : entry.title();
    }

    public void openTopModes(Player player, String current, Consumer<String> chosen) {
        LobbyMenuSettings.TopModes menu = settings.in(messages.language(player)).topModes();
        Menu.Builder builder = Menu.builder(menu.title()).rows(menu.rows());
        for (Map.Entry<String, LobbyMenuSettings.TopModeEntry> entry : menu.entries().entrySet()) {
            String mode = entry.getKey();
            boolean selected = mode.equals(current);
            ItemBuilder icon = entry.getValue().item().lore(selected ? menu.selectedLore() : menu.otherLore()).glow(selected);
            builder.button(entry.getValue().slot(), icon, context -> {
                context.close();
                if (!selected) {
                    chosen.accept(mode);
                }
            });
        }
        builder.build().open(player);
    }

    public void openStats(Player player) {
        core.queries().ask(new FindPlayerStatsQuery(player.getUniqueId())).whenCompleteAsync((stats, error) -> {
            if (player.isOnline()) {
                showStats(player, error == null ? stats : PlayerStats.EMPTY);
            }
        }, core.mainThread());
    }

    private void showStats(Player player, PlayerStats stats) {
        LobbyMenuSettings.Stats menu = settings.in(messages.language(player)).stats();
        Menu.Builder builder = Menu.builder(menu.title()).rows(menu.rows());
        BedWarsLevels.Progress progress = BedWarsLevels.progress(Math.max(0, stats.general().xp()));
        ItemBuilder general = menu.general().item();
        builder.button(menu.general().slot(), general.lore(general.lore().stream()
            .map(line -> LobbyLines.counters(line, stats.general()).replace("{level}", badges.of(progress.level()))).toList()));
        for (Map.Entry<String, MenuSlot> entry : menu.entries().entrySet()) {
            ItemBuilder icon = entry.getValue().item();
            builder.button(entry.getValue().slot(), icon.lore(menu.lore().stream().map(line -> LobbyLines.counters(line, stats.of(entry.getKey()))).toList()));
        }
        builder.build().open(player);
    }
}

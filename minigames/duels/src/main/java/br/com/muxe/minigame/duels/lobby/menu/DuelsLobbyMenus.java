package br.com.muxe.minigame.duels.lobby.menu;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.core.bukkit.menu.Menu;
import br.com.muxe.core.bukkit.network.GameConnector;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.core.common.language.domain.Localized;
import br.com.muxe.minigame.api.lobby.top.TagColors;
import br.com.muxe.minigame.api.lobby.top.TopData;
import br.com.muxe.core.bukkit.play.matchmaking.MatchConnector;
import br.com.muxe.core.bukkit.play.matchmaking.RoomDirectory;
import br.com.muxe.core.bukkit.play.network.ArenaInfo;
import br.com.muxe.minigame.duels.lobby.DuelsTops;
import br.com.muxe.minigame.duels.mode.DuelModes;
import br.com.muxe.minigame.duels.mode.FamilyRules;
import br.com.muxe.minigame.duels.stats.domain.StatsPeriod;
import br.com.muxe.minigame.duels.stats.domain.TopCategory;
import br.com.muxe.minigame.engine.mode.ModeNames;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import org.bukkit.entity.Player;

public final class DuelsLobbyMenus {

    public static final String MAP_PERMISSION = "muxe.duels.map-select";

    private final Localized<LobbyMenuSettings> settings;
    private final Localized<DuelModes> modes;
    private final ModeNames modeNames;
    private final MatchConnector connector;
    private final TopData tops;
    private final TagColors colors;
    private final MessageCatalog messages;
    private final GameConnector games;
    private final KitEditing editKit;

    public DuelsLobbyMenus(Localized<LobbyMenuSettings> settings, Localized<DuelModes> modes, ModeNames modeNames, MatchConnector connector, TopData tops,
                           TagColors colors, MessageCatalog messages, GameConnector games, KitEditing editKit) {
        this.settings = settings;
        this.modes = modes;
        this.modeNames = modeNames;
        this.connector = connector;
        this.tops = tops;
        this.colors = colors;
        this.messages = messages;
        this.games = games;
        this.editKit = editKit;
    }

    @FunctionalInterface
    public interface KitEditing {

        void edit(Player player, String family, String backTitle, Consumer<Player> back);
    }

    @FunctionalInterface
    public interface Play {

        void play(Player player, String mode, Optional<String> arena);
    }

    public boolean hasFamily(String family) {
        return settings.standard().family(family).isPresent();
    }

    public void openFamily(Player player, String family, boolean fromAll) {
        openFamily(player, family, fromAll, Optional.empty());
    }

    public void openChallenge(Player player, Play challenge) {
        openAll(player, Optional.of(challenge));
    }

    private void openFamily(Player player, String family, boolean fromAll, Optional<Play> challenge) {
        Play play = challenge.orElse(connector::join);
        Language language = messages.language(player);
        LobbyMenuSettings menus = settings.in(language);
        Optional<LobbyMenuSettings.FamilyMenu> found = menus.family(family);
        if (found.isEmpty()) {
            return;
        }
        LobbyMenuSettings.FamilyMenu menu = found.get();
        String familyName = familyName(language, family);
        RoomDirectory directory = connector.directory();
        Menu.Builder builder = Menu.builder(menu.title()).rows(menu.rows());
        for (Map.Entry<String, LobbyMenuSettings.ModeSlot> entry : menu.modes().entrySet()) {
            String mode = entry.getKey();
            String modeName = modeNames.in(language, mode);
            String variant = MenuLines.variant(modeName, familyName);
            List<String> top = MenuLines.top(menus.top(), tops.get(TopCategory.WINSTREAK.name(), DuelsTops.modeKey(mode), StatsPeriod.DAILY.name()), colors::of);
            ItemBuilder icon = entry.getValue().item()
                .name(menu.name().orElse(menus.modeName()).replace("{mode}", modeName).replace("{variant}", variant))
                .lore(MenuLines.expand(menu.lore().orElse(menus.modeLore()), top, directory.playersIn(mode)));
            builder.button(entry.getValue().slot(), icon, context -> {
                context.close();
                play.play(context.player(), mode, Optional.empty());
            });
            entry.getValue().mapSlot().ifPresent(slot -> builder.button(slot, menus.mapButton().replacing("variant", variant),
                context -> chooseMap(context.player(), family, mode, fromAll, challenge)));
        }
        menu.editSlot().ifPresent(slot -> builder.button(slot, menus.editButton(), context -> editKit.edit(context.player(), family, menu.title(),
            back -> openFamily(back, family, fromAll, challenge))));
        if (fromAll) {
            builder.button(menu.backSlot(), menus.backButton(), context -> openAll(context.player(), challenge));
        }
        builder.build().open(player);
    }

    public void openAll(Player player) {
        openAll(player, Optional.empty());
    }

    private void openAll(Player player, Optional<Play> challenge) {
        Language language = messages.language(player);
        LobbyMenuSettings menus = settings.in(language);
        LobbyMenuSettings.All menu = menus.all();
        Menu.Builder builder = Menu.builder(menu.title()).rows(menu.rows());
        for (Map.Entry<String, LobbyMenuSettings.Entry> entry : menu.entries().entrySet()) {
            String id = entry.getKey();
            LobbyMenuSettings.Entry slot = entry.getValue();
            int players = switch (slot.action()) {
                case FAMILY, SEPARATE -> connector.directory().playersIn(familyModes(id));
                case GAME -> games.players(slot.group());
                case SOON -> 0;
            };
            List<String> lore = switch (slot.action()) {
                case SEPARATE, GAME -> MenuLines.expand(menu.separateLore(), List.of(), players);
                case FAMILY, SOON -> MenuLines.expand(menu.lore(),
                    MenuLines.top(menus.top(), tops.get(TopCategory.WINSTREAK.name(), id, StatsPeriod.DAILY.name()), colors::of), players);
            };
            ItemBuilder icon = slot.item().amount(MenuLines.amount(players)).lore(lore);
            builder.button(slot.slot(), icon, context -> {
                switch (slot.action()) {
                    case FAMILY, SEPARATE -> openFamily(context.player(), id, true, challenge);
                    case GAME -> {
                        if (challenge.isPresent()) {
                            context.player().sendMessage(messages.get(language, "duel-mode-unavailable"));
                            return;
                        }
                        context.close();
                        games.connect(context.player(), slot.group(), slot.item().name());
                    }
                    case SOON -> context.player().sendMessage(messages.get(language, "coming-soon"));
                }
            });
        }
        builder.build().open(player);
    }

    private void chooseMap(Player player, String family, String mode, boolean fromAll, Optional<Play> challenge) {
        Language language = messages.language(player);
        if (!player.hasPermission(MAP_PERMISSION)) {
            player.sendMessage(messages.get(language, "map-vip-only"));
            return;
        }
        if (connector.directory().arenas(mode).isEmpty()) {
            player.sendMessage(messages.get(language, "map-none"));
            return;
        }
        openMaps(player, family, mode, fromAll, 0, challenge);
    }

    private void openMaps(Player player, String family, String mode, boolean fromAll, int page, Optional<Play> challenge) {
        Play play = challenge.orElse(connector::join);
        Language language = messages.language(player);
        LobbyMenuSettings.Maps menu = settings.in(language).maps();
        RoomDirectory directory = connector.directory();
        List<ArenaInfo> arenas = directory.arenas(mode);
        int perPage = Math.max(1, menu.slots().size());
        int pages = Math.max(1, (arenas.size() + perPage - 1) / perPage);
        int current = Math.max(0, Math.min(page, pages - 1));
        String modeName = modeNames.in(language, mode);
        Menu.Builder builder = Menu.builder(menu.title().replace("{mode}", modeName).replace("{page}", String.valueOf(current + 1))
            .replace("{pages}", String.valueOf(pages))).rows(menu.rows());
        List<ArenaInfo> shown = arenas.subList(current * perPage, Math.min(arenas.size(), (current + 1) * perPage));
        for (int index = 0; index < shown.size(); index++) {
            ArenaInfo arena = shown.get(index);
            RoomDirectory.RoomCount rooms = directory.rooms(mode, arena.name());
            ItemBuilder icon = menu.map().replacing("map", arena.displayName(), "available", String.valueOf(rooms.available()), "total", String.valueOf(rooms.total()));
            builder.button(menu.slots().get(index), icon, context -> {
                context.close();
                play.play(context.player(), mode, Optional.of(arena.name()));
            });
        }
        String title = settings.in(language).family(family).map(LobbyMenuSettings.FamilyMenu::title).orElse(familyName(language, family));
        builder.button(menu.back().slot(), menu.back().item().replacing("family", title), context -> openFamily(context.player(), family, fromAll, challenge));
        if (current > 0) {
            builder.button(menu.previous().slot(), menu.previous().item(), context -> openMaps(context.player(), family, mode, fromAll, current - 1, challenge));
        }
        if (current < pages - 1) {
            builder.button(menu.next().slot(), menu.next().item(), context -> openMaps(context.player(), family, mode, fromAll, current + 1, challenge));
        }
        builder.build().open(player);
    }

    private Set<String> familyModes(String family) {
        return modes.standard().modesOf(family).stream().map(DuelModes.DuelMode::id).collect(Collectors.toSet());
    }

    private String familyName(Language language, String family) {
        return modes.in(language).family(family).map(FamilyRules::name).orElse(family);
    }
}

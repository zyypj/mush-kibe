package br.com.muxe.minigame.duels.match;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.core.bukkit.menu.Menu;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.core.common.language.domain.Localized;
import br.com.muxe.core.bukkit.play.matchmaking.MatchConnector;
import br.com.muxe.core.bukkit.play.matchmaking.RoomDirectory;
import br.com.muxe.core.bukkit.play.network.ArenaInfo;
import br.com.muxe.minigame.duels.lobby.menu.LobbyMenuSettings;
import br.com.muxe.minigame.engine.mode.ModeNames;
import java.util.List;
import java.util.Optional;
import org.bukkit.entity.Player;

public final class PlayAgainMaps {

    private final Localized<LobbyMenuSettings> settings;
    private final MatchConnector connector;
    private final ModeNames modeNames;
    private final MessageCatalog messages;

    public PlayAgainMaps(Localized<LobbyMenuSettings> settings, MatchConnector connector, ModeNames modeNames, MessageCatalog messages) {
        this.settings = settings;
        this.connector = connector;
        this.modeNames = modeNames;
        this.messages = messages;
    }

    public void open(Player player, String mode, int page) {
        Language language = messages.language(player);
        LobbyMenuSettings.Maps menu = settings.in(language).maps();
        List<ArenaInfo> arenas = connector.directory().arenas(mode);
        int perPage = Math.max(1, menu.slots().size());
        int pages = Math.max(1, (arenas.size() + perPage - 1) / perPage);
        int current = Math.max(0, Math.min(page, pages - 1));
        Menu.Builder builder = Menu.builder(menu.title().replace("{mode}", modeNames.in(language, mode)).replace("{page}", String.valueOf(current + 1))
            .replace("{pages}", String.valueOf(pages))).rows(menu.rows());
        List<ArenaInfo> shown = arenas.subList(current * perPage, Math.min(arenas.size(), (current + 1) * perPage));
        for (int index = 0; index < shown.size(); index++) {
            ArenaInfo arena = shown.get(index);
            RoomDirectory.RoomCount rooms = connector.directory().rooms(mode, arena.name());
            ItemBuilder icon = menu.map().replacing("map", arena.displayName(), "available", String.valueOf(rooms.available()), "total", String.valueOf(rooms.total()));
            builder.button(menu.slots().get(index), icon, context -> {
                context.close();
                connector.join(context.player(), mode, Optional.of(arena.name()));
            });
        }
        if (current > 0) {
            builder.button(menu.previous().slot(), menu.previous().item(), context -> open(context.player(), mode, current - 1));
        }
        if (current < pages - 1) {
            builder.button(menu.next().slot(), menu.next().item(), context -> open(context.player(), mode, current + 1));
        }
        builder.build().open(player);
    }
}

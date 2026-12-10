package br.com.muxe.core.bukkit.play.menu;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.core.bukkit.menu.ClickContext;
import br.com.muxe.core.bukkit.menu.Menu;
import br.com.muxe.core.bukkit.network.GameConnector;
import br.com.muxe.core.bukkit.play.matchmaking.MatchConnector;
import br.com.muxe.core.bukkit.play.matchmaking.RoomDirectory;
import br.com.muxe.core.bukkit.play.network.ArenaInfo;
import br.com.muxe.core.bukkit.play.top.PlayTops;
import br.com.muxe.core.bukkit.play.top.TagColors;
import br.com.muxe.core.bukkit.prompt.ChatPrompts;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.core.common.cqrs.command.CommandBus;
import br.com.muxe.core.common.cqrs.query.QueryBus;
import br.com.muxe.core.common.language.domain.Localized;
import br.com.muxe.core.common.play.application.command.ToggleFavouriteMapCommand;
import br.com.muxe.core.common.play.application.query.FindFavouriteMapsQuery;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import org.bukkit.entity.Player;

public final class PlayMenus {

    public static final Duration SEARCH_TIMEOUT = Duration.ofSeconds(60);

    private final Localized<PlaySettings> settings;
    private final Function<String, MatchConnector> connectors;
    private final GameConnector games;
    private final PlayTops tops;
    private final TagColors colors;
    private final MessageCatalog messages;
    private final ChatPrompts prompts;
    private final PlayArrivals arrivals;
    private final CommandBus commands;
    private final QueryBus queries;
    private final Executor mainThread;
    private final Map<String, CustomAction> actions = new ConcurrentHashMap<>();

    public PlayMenus(Localized<PlaySettings> settings, Function<String, MatchConnector> connectors, GameConnector games, PlayTops tops, TagColors colors,
                     MessageCatalog messages, ChatPrompts prompts, PlayArrivals arrivals, CommandBus commands, QueryBus queries, Executor mainThread) {
        this.settings = settings;
        this.connectors = connectors;
        this.games = games;
        this.tops = tops;
        this.colors = colors;
        this.messages = messages;
        this.prompts = prompts;
        this.arrivals = arrivals;
        this.commands = commands;
        this.queries = queries;
        this.mainThread = mainThread;
        arrivals.handleWith(arrival -> actions.containsKey(key(arrival.game(), arrival.action())), this::arrived);
    }

    public void action(String game, String id, CustomAction action) {
        actions.put(key(game, id), action);
    }

    public void clear(String game) {
        actions.keySet().removeIf(key -> key.startsWith(game + ':'));
    }

    public boolean has(String game, String menu) {
        return settings.standard().game(game).flatMap(found -> found.menu(menu)).isPresent();
    }

    public boolean open(Player player, String game, String target) {
        MenuTarget parsed = MenuTarget.parse(target);
        if (parsed.menu().isEmpty() || !has(game, parsed.menu())) {
            return false;
        }
        open(player, game, parsed.menu(), parsed.mode());
        return true;
    }

    public void open(Player player, String game, String menu, Optional<String> mode) {
        load(player, new View(game, menu, mode, Optional.empty(), Optional.empty()));
    }

    public void openChallenge(Player player, String game, String menu, PlayOverride override) {
        load(player, new View(game, menu, Optional.empty(), Optional.empty(), Optional.of(override)));
    }

    public boolean canChooseMap(Player player, String game) {
        return settings.standard().game(game).map(found -> player.hasPermission(found.mapPermission())).orElse(false);
    }

    public void openMaps(Player player, String game, String mode) {
        chooseMap(player, game, mode, Optional.empty(), Optional.empty());
    }

    private void load(Player player, View view) {
        Optional<PlayGame> game = settings.in(messages.language(player)).game(view.game());
        Optional<PlayMenu> menu = game.flatMap(found -> found.menu(view.menu()));
        if (menu.isEmpty()) {
            return;
        }
        Set<String> keys = PlayRenderer.topKeys(game.get(), menu.get(), view.mode());
        tops.load(view.game(), keys, game.get().top().size()).whenCompleteAsync((ignored, error) -> {
            if (player.isOnline()) {
                show(player, view);
            }
        }, mainThread);
    }

    private void show(Player player, View view) {
        Optional<PlayGame> found = settings.in(messages.language(player)).game(view.game());
        Optional<PlayMenu> shown = found.flatMap(game -> game.menu(view.menu()));
        if (shown.isEmpty()) {
            return;
        }
        PlayGame game = found.get();
        PlayMenu menu = shown.get();
        RoomDirectory directory = connectors.apply(view.game()).directory();
        PlayRenderer.Counts counts = new PlayRenderer.Counts() {
            @Override
            public int modes(Set<String> modes) {
                return directory.playersIn(modes);
            }

            @Override
            public int group(String group) {
                return games.players(group);
            }
        };
        String title = PlayRenderer.title(game, menu, view.mode());
        Menu.Builder builder = Menu.builder(title).rows(menu.rows());
        for (PlayRenderer.Icon icon : PlayRenderer.icons(game, menu, view.mode(), counts, key -> tops.of(view.game(), key), colors::of)) {
            builder.button(icon.slot(), icon.item(), context -> click(context, view, title, icon.button()));
        }
        if (view.back().isPresent() && menu.backSlot().isPresent()) {
            CustomAction.Back back = view.back().get();
            builder.button(menu.backSlot().getAsInt(), game.back().replacing("back", back.title()), context -> back.open().accept(context.player()));
        }
        builder.build().open(player);
    }

    private void click(ClickContext context, View view, String title, PlayButton button) {
        Player player = context.player();
        String mode = button.modeOr(view.mode());
        CustomAction.Back here = new CustomAction.Back(title, clicked -> load(clicked, view));
        switch (button.action()) {
            case PLAY -> {
                context.close();
                play(player, view.override(), view.game(), mode, Optional.empty());
            }
            case MAPS -> chooseMap(player, view.game(), mode, Optional.of(here), view.override());
            case MENU -> load(player, new View(view.game(), button.menu(), button.mode().isBlank() ? Optional.empty() : Optional.of(button.mode()),
                Optional.of(here), view.override()));
            case GAME -> {
                if (view.override().isPresent()) {
                    player.sendMessage(messages.get(player, "challenge-mode-unavailable"));
                    return;
                }
                context.close();
                games.connect(player, button.group(), button.item().name() == null ? button.group() : button.item().name());
            }
            case SOON -> player.sendMessage(messages.get(player, "coming-soon"));
            case CUSTOM -> custom(player, view, here, button);
            case NONE -> {
            }
        }
    }

    private void custom(Player player, View view, CustomAction.Back here, PlayButton button) {
        CustomAction action = actions.get(key(view.game(), button.id()));
        if (action != null) {
            action.run(player, button.value(), here);
            return;
        }
        player.closeInventory();
        arrivals.remember(player.getUniqueId(), new Arrival(view.game(), button.id(), button.value(), view.menu(), view.mode()))
            .whenCompleteAsync((ignored, error) -> {
                if (error != null) {
                    player.sendMessage(messages.get(player, "connect-failed"));
                    return;
                }
                games.connect(player, view.game(), button.item().name() == null ? view.game() : button.item().name());
            }, mainThread);
    }

    private void arrived(Player player, Arrival arrival) {
        CustomAction action = actions.get(key(arrival.game(), arrival.action()));
        if (action == null) {
            return;
        }
        Optional<PlayGame> game = settings.in(messages.language(player)).game(arrival.game());
        String title = game.flatMap(found -> found.menu(arrival.menu()).map(menu -> PlayRenderer.title(found, menu, arrival.mode()))).orElse("");
        action.run(player, arrival.value(), new CustomAction.Back(title, back -> {
            if (has(arrival.game(), arrival.menu())) {
                open(back, arrival.game(), arrival.menu(), arrival.mode());
            } else {
                back.closeInventory();
            }
        }));
    }

    private void chooseMap(Player player, String game, String mode, Optional<CustomAction.Back> back, Optional<PlayOverride> override) {
        if (!canChooseMap(player, game)) {
            player.sendMessage(messages.get(player, "map-vip-only"));
            return;
        }
        if (connectors.apply(game).directory().arenas(mode).isEmpty()) {
            player.sendMessage(messages.get(player, "map-none"));
            return;
        }
        loadMaps(player, new Maps(game, mode, back, override), 0, Optional.empty());
    }

    private void loadMaps(Player player, Maps view, int page, Optional<String> search) {
        boolean favourites = settings.standard().game(view.game()).map(found -> found.maps().favourites()).orElse(false);
        if (!favourites) {
            showMaps(player, view, page, search, Set.of());
            return;
        }
        queries.ask(new FindFavouriteMapsQuery(player.getUniqueId(), view.game())).whenCompleteAsync((found, error) -> {
            if (player.isOnline()) {
                showMaps(player, view, page, search, error == null ? found : Set.of());
            }
        }, mainThread);
    }

    private void showMaps(Player player, Maps view, int page, Optional<String> search, Set<String> favourites) {
        Optional<PlayGame> found = settings.in(messages.language(player)).game(view.game());
        if (found.isEmpty()) {
            return;
        }
        PlayGame game = found.get();
        MapsMenu menu = game.maps();
        RoomDirectory directory = connectors.apply(view.game()).directory();
        List<ArenaInfo> arenas = MapOrder.order(directory.arenas(view.mode()), favourites, search);
        if (search.isPresent() && arenas.isEmpty()) {
            player.sendMessage(messages.get(player, "map-search-none", "search", search.get()));
            showMaps(player, view, 0, Optional.empty(), favourites);
            return;
        }
        int perPage = menu.perPage();
        int pages = Math.max(1, (arenas.size() + perPage - 1) / perPage);
        int current = Math.max(0, Math.min(page, pages - 1));
        String modeName = game.modeName(view.mode());
        Menu.Builder builder = Menu.builder(menu.title().replace(PlayGame.MODE, modeName).replace("{page}", String.valueOf(current + 1))
            .replace("{pages}", String.valueOf(pages))).rows(menu.rows());
        List<ArenaInfo> shown = arenas.subList(current * perPage, Math.min(arenas.size(), (current + 1) * perPage));
        for (int index = 0; index < shown.size(); index++) {
            ArenaInfo arena = shown.get(index);
            RoomDirectory.RoomCount rooms = directory.rooms(view.mode(), arena.name());
            ItemBuilder icon = (favourites.contains(arena.name()) ? menu.favourite().orElse(menu.map()) : menu.map())
                .replacing("map", arena.displayName(), "available", String.valueOf(rooms.available()), "total", String.valueOf(rooms.total()));
            builder.button(menu.slots().get(index), icon, context -> {
                if (context.isRightClick() && menu.favourites()) {
                    commands.dispatch(new ToggleFavouriteMapCommand(player.getUniqueId(), view.game(), arena.name()))
                        .whenCompleteAsync((result, error) -> loadMaps(player, view, current, search), mainThread);
                    return;
                }
                context.close();
                play(context.player(), view.override(), view.game(), view.mode(), Optional.of(arena.name()));
            });
        }
        view.back().ifPresent(back -> builder.button(menu.backSlot(), game.back().replacing("back", back.title()), context -> back.open().accept(context.player())));
        menu.random().ifPresent(random -> builder.button(random.slot(), random.item(), context -> {
            List<ArenaInfo> liked = arenas.stream().filter(arena -> favourites.contains(arena.name())).toList();
            if (liked.isEmpty()) {
                context.player().sendMessage(messages.get(context.player(), "map-no-favourites"));
                return;
            }
            context.close();
            play(context.player(), view.override(), view.game(), view.mode(), Optional.of(liked.get(ThreadLocalRandom.current().nextInt(liked.size())).name()));
        }));
        menu.search().ifPresent(searchButton -> builder.button(searchButton.slot(), searchButton.item(), context -> {
            context.close();
            context.player().sendMessage(messages.get(context.player(), "map-search"));
            prompts.ask(context.player(), SEARCH_TIMEOUT, text -> loadMaps(player, view, 0, Optional.of(text)), () -> loadMaps(player, view, 0, Optional.empty()), () -> {
            });
        }));
        if (current > 0) {
            builder.button(menu.previous().slot(), menu.previous().item(), context -> showMaps(context.player(), view, current - 1, search, favourites));
        }
        if (current < pages - 1) {
            builder.button(menu.next().slot(), menu.next().item(), context -> showMaps(context.player(), view, current + 1, search, favourites));
        }
        builder.build().open(player);
    }

    private void play(Player player, Optional<PlayOverride> override, String game, String mode, Optional<String> arena) {
        if (override.isPresent()) {
            override.get().play(player, mode, arena);
            return;
        }
        connectors.apply(game).join(player, mode, arena);
    }

    private static String key(String game, String id) {
        return game + ':' + id;
    }

    private record View(String game, String menu, Optional<String> mode, Optional<CustomAction.Back> back, Optional<PlayOverride> override) {
    }

    private record Maps(String game, String mode, Optional<CustomAction.Back> back, Optional<PlayOverride> override) {
    }
}

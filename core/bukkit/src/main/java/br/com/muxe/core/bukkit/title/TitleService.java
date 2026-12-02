package br.com.muxe.core.bukkit.title;

import br.com.muxe.core.bukkit.nms.PlayerPing;
import br.com.muxe.core.bukkit.permission.PlayerRanks;
import br.com.muxe.core.bukkit.playtime.PlaytimeTracker;
import br.com.muxe.core.bukkit.preference.PreferenceService;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.core.common.account.application.query.AccountProfileView;
import br.com.muxe.core.common.account.application.query.FindAccountQuery;
import br.com.muxe.core.common.cosmetic.application.command.SelectCosmeticCommand;
import br.com.muxe.core.common.cosmetic.application.query.FindCosmeticsQuery;
import br.com.muxe.core.common.cosmetic.domain.CosmeticProfile;
import br.com.muxe.core.common.cqrs.command.CommandBus;
import br.com.muxe.core.common.cqrs.query.QueryBus;
import br.com.muxe.core.common.language.domain.Localized;
import br.com.muxe.core.common.preference.domain.Preference;
import br.com.muxe.core.common.result.Result;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class TitleService implements Listener, Runnable {

    public static final String CATEGORY = "lobby-title";
    public static final String NONE = "nenhum";
    public static final double RANGE = 48;
    public static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");

    private final Localized<TitleSettings> settings;
    private final MessageCatalog messages;
    private final CommandBus commands;
    private final QueryBus queries;
    private final Executor mainThread;
    private final PreferenceService preferences;
    private final PlayerRanks ranks;
    private final PlaytimeTracker playtime;
    private final Optional<PlayerPing> ping;
    private final TitlePackets packets;
    private final Server server;
    private final Logger logger;
    private final Map<UUID, CosmeticProfile> profiles = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> since = new ConcurrentHashMap<>();
    private final Map<UUID, TitleTag> tags = new HashMap<>();
    private long tick;

    public TitleService(Localized<TitleSettings> settings, MessageCatalog messages, CommandBus commands, QueryBus queries, Executor mainThread,
                        PreferenceService preferences, PlayerRanks ranks, PlaytimeTracker playtime, Optional<PlayerPing> ping, TitlePackets packets, Server server,
                        Logger logger) {
        this.settings = settings;
        this.messages = messages;
        this.commands = commands;
        this.queries = queries;
        this.mainThread = mainThread;
        this.preferences = preferences;
        this.ranks = ranks;
        this.playtime = playtime;
        this.ping = ping;
        this.packets = packets;
        this.server = server;
        this.logger = logger;
    }

    public TitleSettings settings(Player player) {
        return settings.in(messages.language(player));
    }

    public boolean owns(Player player, TitleDefinition title) {
        return title.access().grants(player::hasPermission) || profile(player.getUniqueId()).owns(title.id());
    }

    public Optional<String> selected(UUID player) {
        return profile(player).selected().filter(id -> !NONE.equals(id));
    }

    public boolean showOwn(UUID player) {
        return preferences.of(player).on(Preference.SHOW_OWN_TITLE);
    }

    public void toggleOwn(Player player) {
        preferences.change(player.getUniqueId(), Preference.SHOW_OWN_TITLE, preferences.of(player.getUniqueId()).next(Preference.SHOW_OWN_TITLE));
    }

    public void select(Player player, String titleId) {
        UUID id = player.getUniqueId();
        String chosen = selected(id).filter(titleId::equals).isPresent() ? NONE : titleId;
        profiles.compute(id, (ignored, current) -> new CosmeticProfile((current == null ? CosmeticProfile.EMPTY : current).owned(), Optional.of(chosen)));
        commands.dispatch(new SelectCosmeticCommand(id, CATEGORY, chosen)).whenComplete((result, error) -> {
            if (error != null) {
                logger.log(Level.WARNING, "Could not save the title of " + player.getName() + ": " + error.getMessage());
            } else if (result instanceof Result.Failure<Void> failure) {
                logger.warning("Could not save the title of " + player.getName() + ": " + failure.problem().message());
            }
        });
    }

    public TitleValues values(Player player) {
        UUID id = player.getUniqueId();
        OptionalInt milliseconds = ping.map(found -> found.of(player)).orElse(OptionalInt.empty());
        Optional<String> medal = ranks.display(id).medal().map(found -> found.color() + "&l" + found.symbol());
        return new TitleValues(milliseconds, Optional.empty(), playtime.played(id), Optional.ofNullable(since.get(id)), medal);
    }

    public Optional<TitleDefinition> active(Player player) {
        TitleSettings current = settings.standard();
        return selected(player.getUniqueId()).flatMap(current::title).filter(title -> owns(player, title));
    }

    @Override
    public void run() {
        tick++;
        List<? extends Player> online = List.copyOf(server.getOnlinePlayers());
        tags.keySet().removeIf(owner -> {
            boolean gone = server.getPlayer(owner) == null;
            if (gone) {
                tags.get(owner).clear();
            }
            return gone;
        });
        for (Player owner : online) {
            Optional<TitleDefinition> title = active(owner);
            if (title.isEmpty()) {
                TitleTag tag = tags.remove(owner.getUniqueId());
                if (tag != null) {
                    tag.clear();
                }
                continue;
            }
            show(owner, title.get(), online);
        }
    }

    private void show(Player owner, TitleDefinition title, List<? extends Player> online) {
        Location at = owner.getLocation();
        TitleValues values = values(owner);
        boolean showOwn = showOwn(owner.getUniqueId());
        Map<UUID, List<String>> wanted = new HashMap<>();
        for (Player viewer : online) {
            if (!viewer.getWorld().equals(at.getWorld()) || viewer.getLocation().distanceSquared(at) > RANGE * RANGE || !viewer.canSee(owner)) {
                continue;
            }
            if (viewer.equals(owner) && !showOwn) {
                continue;
            }
            TitleSettings current = settings(viewer);
            current.title(title.id()).ifPresent(own -> wanted.put(viewer.getUniqueId(), TitleText.lines(own, values, current.formats(), tick)));
        }
        TitleTag.Spot base = new TitleTag.Spot(at.getX(), at.getY() + title.height(), at.getZ());
        tags.computeIfAbsent(owner.getUniqueId(), ignored -> new TitleTag(packets)).sync(wanted, base, title.spacing());
    }

    public void clear() {
        tags.values().forEach(TitleTag::clear);
        tags.clear();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        UUID id = player.getUniqueId();
        queries.ask(new FindCosmeticsQuery(id, CATEGORY)).whenComplete((profile, error) -> {
            if (error != null) {
                logger.log(Level.WARNING, "Could not load the titles of " + player.getName() + ": " + error.getMessage());
                return;
            }
            mainThread.execute(() -> {
                if (player.isOnline()) {
                    profiles.put(id, profile);
                }
            });
        });
        queries.ask(new FindAccountQuery(id)).whenComplete((account, error) -> {
            if (error == null) {
                account.map(AccountProfileView::firstSeenAt).ifPresent(first -> since.put(id, first.atZone(ZONE).getYear()));
            }
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        profiles.remove(id);
        since.remove(id);
        TitleTag tag = tags.remove(id);
        if (tag != null) {
            tag.clear();
        }
    }

    private CosmeticProfile profile(UUID player) {
        return profiles.getOrDefault(player, CosmeticProfile.EMPTY);
    }
}

package br.com.muxe.minigame.api.lobby.npc;

import br.com.muxe.core.bukkit.api.MuxeCore;
import br.com.muxe.core.bukkit.nms.PlayerSkins;
import br.com.muxe.core.bukkit.npc.Npc;
import br.com.muxe.core.bukkit.npc.NpcDirectory;
import br.com.muxe.core.bukkit.npc.NpcLabelLayout;
import br.com.muxe.core.bukkit.npc.NpcService;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.core.common.language.domain.LanguageLookup;
import br.com.muxe.core.common.language.domain.Localized;
import br.com.muxe.core.bukkit.play.matchmaking.RoomDirectory;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;

public final class LobbyNpcs implements Listener {

    public static final String PERSONAL_PREFIX = "estatisticas:";
    public static final String PERSONAL_ACTION = "estatisticas";
    public static final long BLINK_MILLIS = 500;

    private final Plugin plugin;
    private final Map<String, LobbyNpc> npcs;
    private final Localized<Map<String, LobbyNpc>> translated;
    private final List<String> blinkColors;
    private final Optional<PersonalNpc> personal;
    private final LanguageLookup languages;
    private final NpcLabelLayout labels;
    private final RoomDirectory directory;
    private final BiConsumer<Player, String> actions;
    private NpcService service;

    public LobbyNpcs(Plugin plugin, Localized<List<LobbyNpc>> npcs, NpcLabelLayout labels, List<String> blinkColors, Optional<PersonalNpc> personal,
                     LanguageLookup languages, RoomDirectory directory, BiConsumer<Player, String> actions) {
        this.labels = labels;
        this.plugin = plugin;
        this.translated = npcs.map(LobbyNpcs::byId);
        this.npcs = translated.standard();
        this.blinkColors = List.copyOf(blinkColors);
        this.personal = personal;
        this.languages = languages;
        this.directory = directory;
        this.actions = actions;
    }

    public void start() {
        service = NpcService.startForViewers(plugin, npc -> isPersonal(npc) ? personal.map(PersonalNpc::labels).orElse(labels) : labels,
            (viewer, npc) -> lines(npc, languages.of(viewer.getUniqueId())));
        service.visibleTo((viewer, npc) -> !isPersonal(npc) || npc.id().equals(PERSONAL_PREFIX + viewer.getUniqueId()));
        service.onClick(this::clicked);
        for (LobbyNpc npc : npcs.values()) {
            service.put(new Npc(npc.id(), npc.spot().toLocation(plugin.getServer()), npc.skin()));
        }
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        plugin.getServer().getOnlinePlayers().forEach(this::addPersonalNpc);
        MuxeCore.get().npcDirectory().provide(plugin.getName(), () -> listed(plugin.getName(), npcs.values()));
    }

    public static List<NpcDirectory.Listed> listed(String source, Collection<LobbyNpc> npcs) {
        return npcs.stream().map(npc -> new NpcDirectory.Listed(source, npc.id(), npc.action(), npc.spot().describe())).toList();
    }

    public void stop() {
        MuxeCore.get().npcDirectory().clear(plugin.getName());
        if (service != null) {
            service.stop();
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        addPersonalNpc(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        service.remove(PERSONAL_PREFIX + event.getPlayer().getUniqueId());
    }

    private void addPersonalNpc(Player player) {
        personal.ifPresent(npc -> service.put(new Npc(PERSONAL_PREFIX + player.getUniqueId(), npc.spot().toLocation(plugin.getServer()), PlayerSkins.of(player))));
    }

    private List<String> lines(Npc npc, Language language) {
        if (isPersonal(npc)) {
            UUID owner = UUID.fromString(npc.id().substring(PERSONAL_PREFIX.length()));
            return personal.map(settings -> settings.lines().apply(owner, language)).orElse(List.of());
        }
        LobbyNpc lobbyNpc = translated.in(language).get(npc.id());
        if (lobbyNpc == null) {
            return List.of();
        }
        int players = directory.playersIn(Set.copyOf(lobbyNpc.players()));
        return NpcLines.of(lobbyNpc.lines(), players, NpcLines.blink(blinkColors, System.currentTimeMillis(), BLINK_MILLIS));
    }

    private static boolean isPersonal(Npc npc) {
        return npc.id().startsWith(PERSONAL_PREFIX);
    }

    private static Map<String, LobbyNpc> byId(List<LobbyNpc> npcs) {
        return npcs.stream().collect(Collectors.toMap(LobbyNpc::id, npc -> npc, (first, second) -> first, LinkedHashMap::new));
    }

    private void clicked(Player player, Npc npc) {
        if (isPersonal(npc)) {
            actions.accept(player, PERSONAL_ACTION);
            return;
        }
        Optional.ofNullable(npcs.get(npc.id())).ifPresent(lobbyNpc -> actions.accept(player, lobbyNpc.action()));
    }
}

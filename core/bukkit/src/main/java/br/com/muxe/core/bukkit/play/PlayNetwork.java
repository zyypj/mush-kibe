package br.com.muxe.core.bukkit.play;

import br.com.muxe.core.bukkit.api.MuxeCore;
import br.com.muxe.core.bukkit.network.GameConnector;
import br.com.muxe.core.bukkit.play.matchmaking.MatchConnector;
import br.com.muxe.core.bukkit.play.menu.PlayArrivals;
import br.com.muxe.core.bukkit.play.menu.PlayMenus;
import br.com.muxe.core.bukkit.play.menu.PlaySettings;
import br.com.muxe.core.bukkit.play.network.PlayPackets;
import br.com.muxe.core.bukkit.play.top.PlayTops;
import br.com.muxe.core.bukkit.play.top.TagColors;
import br.com.muxe.core.bukkit.prompt.ChatPrompts;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.core.common.language.domain.Localized;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public final class PlayNetwork {

    public static final String SECTION = "play";

    private final MuxeCore core;
    private final MessageCatalog messages;
    private final ModeNaming names;
    private final Map<String, MatchConnector> connectors = new ConcurrentHashMap<>();
    private PlayMenus menus;

    public PlayNetwork(MuxeCore core, MessageCatalog messages, ModeNaming names) {
        this.core = core;
        this.messages = messages;
        this.names = names;
    }

    public void start(Plugin plugin) {
        PlayPackets.registerAll(core.packetRegistry());
        core.packets().subscribe(PlayPackets.ROOMS, context -> connector(context.packet().game()).directory().update(context.packet()));
        Localized<PlaySettings> settings = core.texts().map(root -> PlaySettings.from(root.getConfigurationSection(SECTION)));
        PlayArrivals arrivals = new PlayArrivals(plugin, core.store(), core.async(), core.mainThread(), plugin.getLogger());
        plugin.getServer().getPluginManager().registerEvents(arrivals, plugin);
        menus = new PlayMenus(settings, this::connector, new GameConnector(core.servers(), core.network(), core.mainThread(), messages),
            new PlayTops(core.queries(), core.clock(), settings.standard().topRefresh(), plugin.getLogger()), new TagColors(core), messages,
            ChatPrompts.start(plugin, core.clock()), arrivals, core.commands(), core.queries(), core.mainThread());
    }

    public PlayMenus menus() {
        if (menus == null) {
            throw new IllegalStateException("The play menus start with the core");
        }
        return menus;
    }

    public MatchConnector connector(String game) {
        return connectors.computeIfAbsent(game, id -> new MatchConnector(id, core, messages, (player, mode) -> names.name(player, id, mode)));
    }

    @FunctionalInterface
    public interface ModeNaming {

        String name(Player player, String game, String mode);
    }
}

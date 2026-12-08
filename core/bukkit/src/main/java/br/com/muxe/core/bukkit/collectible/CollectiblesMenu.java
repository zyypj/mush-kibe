package br.com.muxe.core.bukkit.collectible;

import br.com.muxe.core.bukkit.menu.Menu;
import br.com.muxe.core.bukkit.text.Colors;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.core.bukkit.title.TitleMenus;
import br.com.muxe.core.bukkit.title.TitlePages;
import br.com.muxe.core.bukkit.title.TitleService;
import br.com.muxe.core.bukkit.title.TitleSettings;
import br.com.muxe.core.common.language.domain.Localized;
import java.util.Optional;
import org.bukkit.entity.Player;

public final class CollectiblesMenu {

    public static final String SOON = "collectibles-soon";

    private final Localized<CollectiblesSettings> settings;
    private final TitleService titles;
    private final TitleMenus titleMenus;
    private final MessageCatalog messages;

    public CollectiblesMenu(Localized<CollectiblesSettings> settings, TitleService titles, TitleMenus titleMenus, MessageCatalog messages) {
        this.settings = settings;
        this.titles = titles;
        this.titleMenus = titleMenus;
        this.messages = messages;
    }

    public void open(Player player) {
        CollectiblesSettings current = settings.in(messages.language(player));
        Menu.Builder menu = Menu.builder(current.title()).rows(current.rows());
        for (CollectiblesPages.Shown shown : CollectiblesPages.page(current, summary(player))) {
            menu.button(shown.slot(), shown.icon(), context -> {
                if (shown.opens().filter(CollectiblesSettings.TITLES::equals).isPresent()) {
                    titleMenus.openMain(context.player(), Optional.of(this::open));
                } else {
                    context.player().sendMessage(messages.get(context.player(), SOON));
                }
            });
        }
        menu.build().open(player);
    }

    private CollectiblesPages.TitleSummary summary(Player player) {
        TitleSettings current = titles.settings(player);
        TitlePages.Counts counts = TitlePages.Counts.of(current.all(), title -> titles.owns(player, title));
        Optional<String> selected = titles.active(player).flatMap(active -> current.title(active.id())).map(title -> Colors.strip(Colors.translate(title.name())));
        return new CollectiblesPages.TitleSummary(counts, selected);
    }
}

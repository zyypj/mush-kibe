package br.com.muxe.core.bukkit.title;

import br.com.muxe.core.bukkit.menu.Menu;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.bukkit.entity.Player;

public final class TitleMenus {

    public static final String LOCKED = "title-locked";

    private final TitleService service;
    private final MessageCatalog messages;

    public TitleMenus(TitleService service, MessageCatalog messages) {
        this.service = service;
        this.messages = messages;
    }

    public void openMain(Player player, Optional<Consumer<Player>> back) {
        TitleSettings current = service.settings(player);
        Menu.Builder menu = Menu.builder(current.main().title()).rows(current.main().rows());
        open(player, menu, TitlePages.main(current, viewer(player), back.isPresent()), back, () -> openMain(player, back));
    }

    public void openCategory(Player player, String categoryId, int page, Optional<Consumer<Player>> back) {
        TitleSettings current = service.settings(player);
        Optional<TitleCategory> category = current.category(categoryId);
        if (category.isEmpty()) {
            back.ifPresent(open -> open.accept(player));
            return;
        }
        Menu.Builder menu = Menu.builder(TitlePages.pageTitle(current, category.get(), page)).rows(current.page().rows());
        open(player, menu, TitlePages.category(current, category.get(), page, viewer(player), back.isPresent()), back,
            () -> openCategory(player, categoryId, page, back));
    }

    public TitlePages.Viewer viewer(Player player) {
        return new TitlePages.Viewer(player.getName(), title -> service.owns(player, title), service.selected(player.getUniqueId()),
            service.showOwn(player.getUniqueId()), service.values(player));
    }

    private void open(Player player, Menu.Builder menu, List<TitlePages.Shown> shown, Optional<Consumer<Player>> back, Runnable reopen) {
        for (TitlePages.Shown entry : shown) {
            menu.button(entry.slot(), entry.icon(), context -> click(context.player(), entry, back, reopen));
        }
        menu.build().open(player);
    }

    private void click(Player player, TitlePages.Shown entry, Optional<Consumer<Player>> back, Runnable reopen) {
        switch (entry.click()) {
            case CATEGORY -> openCategory(player, entry.value().orElseThrow(), 0, Optional.of(viewer -> openMain(viewer, back)));
            case SELECT -> {
                service.select(player, entry.value().orElseThrow());
                reopen.run();
            }
            case LOCKED -> player.sendMessage(messages.get(player, LOCKED));
            case TOGGLE_OWN -> {
                service.toggleOwn(player);
                reopen.run();
            }
            case PREVIOUS, NEXT -> reopenPage(player, entry, back);
            case BACK -> back.ifPresent(open -> open.accept(player));
        }
    }

    private void reopenPage(Player player, TitlePages.Shown entry, Optional<Consumer<Player>> back) {
        String value = entry.value().orElseThrow();
        int separator = value.lastIndexOf(TitlePages.PAGE_SEPARATOR);
        openCategory(player, value.substring(0, separator), Integer.parseInt(value.substring(separator + 1)), back);
    }
}

package br.com.muxe.core.bukkit.title;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.core.bukkit.text.Colors;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

public final class TitlePages {

    public static final String PAGE_SEPARATOR = ":";

    private TitlePages() {
    }

    public static List<Shown> main(TitleSettings settings, Viewer viewer, boolean withBack) {
        List<Shown> shown = new ArrayList<>();
        for (TitleCategory category : settings.categories()) {
            Counts counts = Counts.of(category.titles(), viewer.owns());
            List<String> lore = settings.main().categoryLore().stream().map(line -> Colors.translate(counts.fill(line))).toList();
            shown.add(new Shown(category.slot(), category.item().lore(lore), Click.CATEGORY, Optional.of(category.id())));
        }
        if (withBack) {
            shown.add(new Shown(settings.main().back().slot(), settings.main().back().item(), Click.BACK, Optional.empty()));
        }
        shown.add(ownToggle(settings.main().ownTitle(), viewer.showOwn()));
        return shown;
    }

    public static List<Shown> category(TitleSettings settings, TitleCategory category, int page, Viewer viewer, boolean withBack) {
        TitleSettings.Page layout = settings.page();
        int current = Math.clamp(page, 0, pages(settings, category) - 1);
        List<Shown> shown = new ArrayList<>();
        List<TitleDefinition> titles = category.titles();
        int first = current * layout.slots().size();
        for (int index = first; index < Math.min(titles.size(), first + layout.slots().size()); index++) {
            TitleDefinition title = titles.get(index);
            shown.add(title(settings, title, layout.slots().get(index - first), viewer));
        }
        if (current > 0) {
            shown.add(new Shown(layout.previous().slot(), layout.previous().item(), Click.PREVIOUS, Optional.of(category.id() + PAGE_SEPARATOR + (current - 1))));
        }
        if (current < pages(settings, category) - 1) {
            shown.add(new Shown(layout.next().slot(), layout.next().item(), Click.NEXT, Optional.of(category.id() + PAGE_SEPARATOR + (current + 1))));
        }
        if (withBack) {
            shown.add(new Shown(layout.back().slot(), layout.back().item(), Click.BACK, Optional.empty()));
        }
        shown.add(ownToggle(settings.main().ownTitle(), viewer.showOwn()));
        return shown;
    }

    public static int pages(TitleSettings settings, TitleCategory category) {
        int perPage = settings.page().slots().size();
        return Math.max(1, (category.titles().size() + perPage - 1) / perPage);
    }

    public static String pageTitle(TitleSettings settings, TitleCategory category, int page) {
        int pages = pages(settings, category);
        return settings.page().title()
            .replace("{category}", Colors.strip(Colors.translate(category.name())))
            .replace("{page}", Integer.toString(Math.clamp(page, 0, pages - 1) + 1))
            .replace("{pages}", Integer.toString(pages));
    }

    static Shown title(TitleSettings settings, TitleDefinition title, int slot, Viewer viewer) {
        TitleSettings.Texts texts = settings.page().texts();
        boolean owned = viewer.owns().test(title);
        boolean selected = owned && viewer.selected().filter(title.id()::equals).isPresent();
        List<String> lore = new ArrayList<>();
        lore.add(" ");
        lore.add(texts.previewTitle());
        lore.add(texts.preview().replace("{preview}", TitleText.preview(title, viewer.values(), settings.formats())));
        String access = texts.access().get(title.access());
        if (access != null) {
            lore.add(" ");
            lore.add(access);
        }
        lore.add(" ");
        lore.add(selected ? texts.selected() : owned ? texts.select() : texts.locked());
        ItemBuilder icon = title.item().lore(lore.stream().map(Colors::translate).toList()).glow(selected);
        return new Shown(slot, icon, owned ? Click.SELECT : Click.LOCKED, Optional.of(title.id()));
    }

    static Shown ownToggle(TitleSettings.Toggle toggle, boolean on) {
        List<String> lore = new ArrayList<>(toggle.lore());
        lore.add(" ");
        lore.add(on ? toggle.disable() : toggle.enable());
        return new Shown(toggle.slot(), (on ? toggle.on() : toggle.off()).lore(lore.stream().map(Colors::translate).toList()), Click.TOGGLE_OWN, Optional.empty());
    }

    public record Viewer(String name, Predicate<TitleDefinition> owns, Optional<String> selected, boolean showOwn, TitleValues values) {

        public Viewer {
            Objects.requireNonNull(name, "name");
            Objects.requireNonNull(owns, "owns");
            Objects.requireNonNull(selected, "selected");
            Objects.requireNonNull(values, "values");
        }
    }

    public record Counts(int owned, int total) {

        public static Counts of(List<TitleDefinition> titles, Predicate<TitleDefinition> owns) {
            return new Counts((int) titles.stream().filter(owns).count(), titles.size());
        }

        public int percent() {
            return total == 0 ? 0 : owned * 100 / total;
        }

        public String fill(String line) {
            return line.replace("{owned}", Integer.toString(owned)).replace("{total}", Integer.toString(total)).replace("{percent}", Integer.toString(percent()));
        }
    }

    public enum Click {
        CATEGORY,
        SELECT,
        LOCKED,
        TOGGLE_OWN,
        PREVIOUS,
        NEXT,
        BACK
    }

    public record Shown(int slot, ItemBuilder icon, Click click, Optional<String> value) {
    }
}

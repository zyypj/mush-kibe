package br.com.muxe.core.bukkit.collectible;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.core.bukkit.text.Colors;
import br.com.muxe.core.bukkit.title.TitlePages;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class CollectiblesPages {

    private CollectiblesPages() {
    }

    public static List<Shown> page(CollectiblesSettings settings, TitleSummary titles) {
        List<Shown> shown = new ArrayList<>();
        for (CollectiblesSettings.Entry entry : settings.entries()) {
            if (entry.opens().filter(CollectiblesSettings.TITLES::equals).isPresent()) {
                List<String> lore = new ArrayList<>();
                lore.add(titles.counts().fill(settings.count()));
                lore.add(" ");
                lore.addAll(entry.description());
                lore.add(" ");
                lore.add(settings.selected().replace("{name}", titles.selected().orElse(settings.none())));
                lore.add(" ");
                lore.add(settings.click());
                ItemBuilder icon = entry.item().lore(lore.stream().map(Colors::translate).toList()).glow(titles.selected().isPresent());
                shown.add(new Shown(entry.slot(), icon, entry.opens()));
                continue;
            }
            shown.add(new Shown(entry.slot(), entry.item(), entry.opens()));
        }
        return shown;
    }

    public record TitleSummary(TitlePages.Counts counts, Optional<String> selected) {

        public TitleSummary {
            Objects.requireNonNull(counts, "counts");
            Objects.requireNonNull(selected, "selected");
        }
    }

    public record Shown(int slot, ItemBuilder icon, Optional<String> opens) {
    }
}

package br.com.muxe.core.bukkit.play.menu;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.configuration.ConfigurationSection;

public record MapsMenu(String title, int rows, List<Integer> slots, ItemBuilder map, Optional<ItemBuilder> favourite, int backSlot, Optional<PlaySlot> random,
                       Optional<PlaySlot> search, PlaySlot previous, PlaySlot next) {

    public MapsMenu {
        Objects.requireNonNull(title, "title");
        slots = List.copyOf(slots);
    }

    static MapsMenu from(ConfigurationSection section) {
        ConfigurationSection favourite = section.getConfigurationSection("favourite");
        return new MapsMenu(section.getString("title", "{mode}"), section.getInt("rows", 6), section.getIntegerList("slots"),
            ItemBuilder.from(PlaySettings.required(section, "map")), favourite == null ? Optional.empty() : Optional.of(ItemBuilder.from(favourite)),
            section.getInt("back-slot", 48), PlaySlot.optional(section, "random"), PlaySlot.optional(section, "search"),
            PlaySlot.from(PlaySettings.required(section, "previous")), PlaySlot.from(PlaySettings.required(section, "next")));
    }

    public boolean favourites() {
        return favourite.isPresent();
    }

    public int perPage() {
        return Math.max(1, slots.size());
    }
}

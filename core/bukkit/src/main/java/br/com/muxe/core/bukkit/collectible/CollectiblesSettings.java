package br.com.muxe.core.bukkit.collectible;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.configuration.ConfigurationSection;

public record CollectiblesSettings(String title, int rows, List<Entry> entries, String count, String selected, String none, String click) {

    public static final String SECTION = "menus.collectibles";
    public static final String TITLES = "titles";

    public CollectiblesSettings {
        Objects.requireNonNull(title, "title");
        entries = List.copyOf(entries);
        Objects.requireNonNull(count, "count");
        Objects.requireNonNull(selected, "selected");
        Objects.requireNonNull(none, "none");
        Objects.requireNonNull(click, "click");
    }

    public static CollectiblesSettings from(ConfigurationSection section) {
        List<Entry> entries = new ArrayList<>();
        ConfigurationSection entrySection = Objects.requireNonNull(section.getConfigurationSection("entries"), "Missing configuration section " + section.getCurrentPath() + ".entries");
        for (String id : entrySection.getKeys(false)) {
            ConfigurationSection entry = Objects.requireNonNull(entrySection.getConfigurationSection(id));
            entries.add(new Entry(id, entry.getInt("slot"), ItemBuilder.from(Objects.requireNonNull(entry.getConfigurationSection("item"), "Missing item of " + id)),
                Optional.ofNullable(entry.getString("opens")), entry.getStringList("description")));
        }
        return new CollectiblesSettings(section.getString("title", "Cosméticos"), section.getInt("rows", 5), entries, section.getString("count", "&8{owned}/{total} ({percent}%)"),
            section.getString("selected", "&7Selecionado: &a{name}"), section.getString("none", "Nenhuma"), section.getString("click", "&eClique para ver mais."));
    }

    public record Entry(String id, int slot, ItemBuilder item, Optional<String> opens, List<String> description) {

        public Entry {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(item, "item");
            Objects.requireNonNull(opens, "opens");
            description = List.copyOf(description);
        }
    }
}

package br.com.muxe.minigame.duels.lobby.kit;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.minigame.api.cosmetic.menu.MenuSlot;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.configuration.ConfigurationSection;

public record KitEditorSettings(String title, int rows, String name, List<String> lore, Map<String, Entry> kits, MenuSlot back, Editor editor) {

    public KitEditorSettings {
        lore = List.copyOf(lore);
        kits = Collections.unmodifiableMap(new LinkedHashMap<>(kits));
    }

    public static KitEditorSettings from(ConfigurationSection section) {
        ConfigurationSection kits = required(section, "kits");
        Map<String, Entry> entries = new LinkedHashMap<>();
        for (String kit : kits.getKeys(false)) {
            ConfigurationSection entry = required(kits, kit);
            entries.put(kit, new Entry(entry.getInt("slot"), entry.getString("name", kit), ItemBuilder.from(required(entry, "icon"))));
        }
        ConfigurationSection editor = required(section, "editor");
        return new KitEditorSettings(section.getString("title", ""), section.getInt("rows", 6), section.getString("name", "&a{kit}"), section.getStringList("lore"),
            entries, MenuSlot.from(required(section, "back")), new Editor(editor.getString("title", "{kit}"), ItemBuilder.from(required(editor, "separator")),
                MenuSlot.from(required(editor, "reset")), MenuSlot.from(required(editor, "back")), MenuSlot.from(required(editor, "save"))));
    }

    public Optional<Entry> kit(String id) {
        return Optional.ofNullable(kits.get(id));
    }

    public String kitName(String id) {
        return kit(id).map(Entry::name).orElse(id);
    }

    public record Entry(int slot, String name, ItemBuilder icon) {
    }

    public record Editor(String title, ItemBuilder separator, MenuSlot reset, MenuSlot back, MenuSlot save) {
    }

    private static ConfigurationSection required(ConfigurationSection section, String path) {
        return Objects.requireNonNull(section.getConfigurationSection(path), "Missing configuration section " + section.getCurrentPath() + "." + path);
    }
}

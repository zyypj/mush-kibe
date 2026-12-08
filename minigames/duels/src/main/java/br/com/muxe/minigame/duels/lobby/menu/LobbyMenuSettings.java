package br.com.muxe.minigame.duels.lobby.menu;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.minigame.api.cosmetic.menu.MenuSlot;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import org.bukkit.configuration.ConfigurationSection;

public record LobbyMenuSettings(
    TopLines top,
    String modeName,
    List<String> modeLore,
    ItemBuilder mapButton,
    ItemBuilder editButton,
    ItemBuilder backButton,
    Map<String, FamilyMenu> families,
    Maps maps,
    All all
) {

    public LobbyMenuSettings {
        modeLore = List.copyOf(modeLore);
        families = Collections.unmodifiableMap(new LinkedHashMap<>(families));
    }

    public static LobbyMenuSettings from(ConfigurationSection section) {
        ConfigurationSection families = required(section, "families");
        Map<String, FamilyMenu> menus = new LinkedHashMap<>();
        for (String family : families.getKeys(false)) {
            menus.put(family, FamilyMenu.from(required(families, family)));
        }
        return new LobbyMenuSettings(
            TopLines.from(required(section, "top")),
            section.getString("mode-button.name", "&a{mode}"),
            section.getStringList("mode-button.lore"),
            item(section, "map-button"),
            item(section, "edit-button"),
            item(section, "back-button"),
            menus,
            Maps.from(required(section, "maps")),
            All.from(required(section, "all"))
        );
    }

    public Optional<FamilyMenu> family(String id) {
        return Optional.ofNullable(families.get(id));
    }

    public record TopLines(List<String> lines, String nobody) {

        public TopLines {
            lines = List.copyOf(lines);
        }

        static TopLines from(ConfigurationSection section) {
            return new TopLines(section.getStringList("lines"), section.getString("nobody", "..."));
        }
    }

    public record FamilyMenu(String title, int rows, OptionalInt editSlot, int backSlot, Optional<String> name, Optional<List<String>> lore,
                             Map<String, ModeSlot> modes) {

        public FamilyMenu {
            lore = lore.map(List::copyOf);
            modes = Collections.unmodifiableMap(new LinkedHashMap<>(modes));
        }

        static FamilyMenu from(ConfigurationSection section) {
            ConfigurationSection modes = required(section, "modes");
            Map<String, ModeSlot> slots = new LinkedHashMap<>();
            for (String mode : modes.getKeys(false)) {
                ConfigurationSection slot = required(modes, mode);
                slots.put(mode, new ModeSlot(slot.getInt("slot"), slot.isInt("map-slot") ? OptionalInt.of(slot.getInt("map-slot")) : OptionalInt.empty(), item(slot, "item")));
            }
            return new FamilyMenu(
                section.getString("title", ""),
                section.getInt("rows", 4),
                section.isInt("edit-slot") ? OptionalInt.of(section.getInt("edit-slot")) : OptionalInt.empty(),
                section.getInt("back-slot", 31),
                Optional.ofNullable(section.getString("name")),
                section.isList("lore") ? Optional.of(section.getStringList("lore")) : Optional.empty(),
                slots
            );
        }
    }

    public record ModeSlot(int slot, OptionalInt mapSlot, ItemBuilder item) {
    }

    public record Maps(String title, int rows, List<Integer> slots, ItemBuilder map, MenuSlot back, MenuSlot previous, MenuSlot next) {

        public Maps {
            slots = List.copyOf(slots);
        }

        static Maps from(ConfigurationSection section) {
            return new Maps(section.getString("title", "{mode}"), section.getInt("rows", 6), section.getIntegerList("slots"), item(section, "map"),
                MenuSlot.from(required(section, "back")), MenuSlot.from(required(section, "previous")), MenuSlot.from(required(section, "next")));
        }
    }

    public record All(String title, int rows, List<String> lore, List<String> separateLore, Map<String, Entry> entries) {

        public All {
            lore = List.copyOf(lore);
            separateLore = List.copyOf(separateLore);
            entries = Collections.unmodifiableMap(new LinkedHashMap<>(entries));
        }

        static All from(ConfigurationSection section) {
            ConfigurationSection entries = required(section, "entries");
            Map<String, Entry> all = new LinkedHashMap<>();
            for (String id : entries.getKeys(false)) {
                ConfigurationSection entry = required(entries, id);
                all.put(id, new Entry(entry.getInt("slot"), Action.parse(entry.getString("action", "")), entry.getString("group", ""), item(entry, "item")));
            }
            return new All(section.getString("title", ""), section.getInt("rows", 5), section.getStringList("lore"), section.getStringList("separate-lore"), all);
        }
    }

    public record Entry(int slot, Action action, String group, ItemBuilder item) {
    }

    public enum Action {
        FAMILY,
        SEPARATE,
        GAME,
        SOON;

        static Action parse(String value) {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        }
    }

    private static ItemBuilder item(ConfigurationSection parent, String path) {
        return ItemBuilder.from(required(parent, path));
    }

    private static ConfigurationSection required(ConfigurationSection parent, String path) {
        return Objects.requireNonNull(parent.getConfigurationSection(path), "Missing configuration section " + parent.getCurrentPath() + "." + path);
    }
}

package br.com.muxe.minigame.duels.lobby.menu;

import br.com.muxe.core.bukkit.effect.SoundCue;
import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.minigame.api.cosmetic.menu.MenuSlot;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

public record DuelsMenuSettings(
    MenuSlot menuItem,
    List<String> familyOrder,
    List<Integer> familySlots,
    Map<String, ItemBuilder> familyIcons,
    Main main,
    Levels levels,
    Redeem redeem,
    Preferences preferences
) {

    public DuelsMenuSettings {
        familyOrder = List.copyOf(familyOrder);
        familySlots = List.copyOf(familySlots);
        familyIcons = Collections.unmodifiableMap(new LinkedHashMap<>(familyIcons));
        if (familyOrder.size() > familySlots.size()) {
            throw new IllegalArgumentException("There are more families than family slots");
        }
    }

    public static DuelsMenuSettings from(ConfigurationSection lobby) {
        ConfigurationSection icons = required(lobby, "family-icons");
        Map<String, ItemBuilder> familyIcons = new LinkedHashMap<>();
        for (String family : icons.getKeys(false)) {
            familyIcons.put(family, ItemBuilder.from(required(icons, family)));
        }
        return new DuelsMenuSettings(
            MenuSlot.from(required(lobby, "menu-item")),
            lobby.getStringList("family-order"),
            lobby.getIntegerList("family-slots"),
            familyIcons,
            Main.from(required(lobby, "duels-menu")),
            Levels.from(required(lobby, "levels-menu")),
            Redeem.from(required(lobby, "redeem-menu")),
            Preferences.from(required(lobby, "preferences-menu"))
        );
    }

    public ItemBuilder icon(String family) {
        return Optional.ofNullable(familyIcons.get(family)).orElseGet(() -> ItemBuilder.of(Material.PAPER));
    }

    public record Main(String title, int rows, MenuSlot missions, MenuSlot cosmetics, MenuSlot levels, List<String> levelsTop, MenuSlot kits, MenuSlot preferences) {

        public Main {
            levelsTop = List.copyOf(levelsTop);
        }

        static Main from(ConfigurationSection section) {
            return new Main(section.getString("title", ""), section.getInt("rows", 3), slot(section, "missions"), slot(section, "cosmetics"), slot(section, "levels"),
                section.getStringList("levels-top"), slot(section, "kits"), slot(section, "preferences"));
        }
    }

    public record Levels(String title, int rows, String name, List<String> lore, List<String> selected, List<String> select, MenuSlot redeem, MenuSlot back,
                         MenuSlot list) {

        public Levels {
            lore = List.copyOf(lore);
            selected = List.copyOf(selected);
            select = List.copyOf(select);
        }

        static Levels from(ConfigurationSection section) {
            return new Levels(section.getString("title", ""), section.getInt("rows", 5), section.getString("name", "&a{family}"), section.getStringList("lore"),
                section.getStringList("selected"), section.getStringList("select"), slot(section, "redeem"), slot(section, "back"), slot(section, "list"));
        }
    }

    public record Redeem(String title, int rows, List<String> click, MenuSlot back) {

        public Redeem {
            click = List.copyOf(click);
        }

        static Redeem from(ConfigurationSection section) {
            return new Redeem(section.getString("title", ""), section.getInt("rows", 5), section.getStringList("click"), slot(section, "back"));
        }
    }

    public record Preferences(String title, int rows, String enabled, String disabled, String enableClick, String disableClick, ItemBuilder onDye, ItemBuilder offDye,
                              Map<String, Toggle> toggles, Ping ping, MenuSlot back, Optional<SoundCue> changeSound) {

        public static final String SPECTATORS = "spectators";
        public static final String QUICK_PLAY = "quick-play";
        public static final String PROJECTILE_TRAILS = "projectile-trails";

        public Preferences {
            toggles = Collections.unmodifiableMap(new LinkedHashMap<>(toggles));
        }

        static Preferences from(ConfigurationSection section) {
            ConfigurationSection toggles = required(section, "toggles");
            Map<String, Toggle> all = new LinkedHashMap<>();
            for (String id : toggles.getKeys(false)) {
                ConfigurationSection toggle = required(toggles, id);
                all.put(id, new Toggle(toggle.getInt("slot"), toggle.getInt("dye-slot"), ItemBuilder.from(required(toggle, "item"))));
            }
            return new Preferences(section.getString("title", ""), section.getInt("rows", 4), section.getString("enabled", "&aAtivado"),
                section.getString("disabled", "&cDesativado"), section.getString("enable-click", ""), section.getString("disable-click", ""),
                ItemBuilder.from(required(section, "on-dye")), ItemBuilder.from(required(section, "off-dye")), all, Ping.from(required(section, "ping")),
                slot(section, "back"), SoundCue.from(section.getConfigurationSection("change-sound")));
        }
    }

    public record Toggle(int slot, int dyeSlot, ItemBuilder item) {
    }

    public record Ping(int slot, int dyeSlot, ItemBuilder item, Map<Integer, String> names, String line, String selectedLine, Map<Integer, ItemBuilder> dyes) {

        public Ping {
            names = Collections.unmodifiableMap(new LinkedHashMap<>(names));
            dyes = Map.copyOf(dyes);
        }

        static Ping from(ConfigurationSection section) {
            ConfigurationSection names = required(section, "names");
            Map<Integer, String> all = new LinkedHashMap<>();
            for (String range : names.getKeys(false)) {
                all.put(Integer.parseInt(range), names.getString(range));
            }
            Map<Integer, ItemBuilder> dyes = new HashMap<>();
            ConfigurationSection dyeSection = section.getConfigurationSection("dyes");
            if (dyeSection != null) {
                for (String range : dyeSection.getKeys(false)) {
                    dyes.put(Integer.parseInt(range), ItemBuilder.from(required(dyeSection, range)));
                }
            }
            return new Ping(section.getInt("slot"), section.getInt("dye-slot"), ItemBuilder.from(required(section, "item")), all,
                section.getString("line", "&7- {name}"), section.getString("selected-line", "&a- {name}"), dyes);
        }

        public Optional<ItemBuilder> dye(int range) {
            return Optional.ofNullable(dyes.get(range));
        }

        public String name(int range) {
            return names.getOrDefault(range, range + " ms");
        }
    }

    private static MenuSlot slot(ConfigurationSection section, String path) {
        return MenuSlot.from(required(section, path));
    }

    private static ConfigurationSection required(ConfigurationSection section, String path) {
        return Objects.requireNonNull(section.getConfigurationSection(path), "Missing configuration section " + section.getCurrentPath() + "." + path);
    }
}

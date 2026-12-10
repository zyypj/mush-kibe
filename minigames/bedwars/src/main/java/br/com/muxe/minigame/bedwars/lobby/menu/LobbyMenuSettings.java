package br.com.muxe.minigame.bedwars.lobby.menu;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.minigame.api.cosmetic.menu.MenuSlot;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.bukkit.configuration.ConfigurationSection;

public record LobbyMenuSettings(TopModes topModes, Stats stats) {

    public static LobbyMenuSettings from(ConfigurationSection menus) {
        return new LobbyMenuSettings(TopModes.from(section(menus, "top-modes")), Stats.from(section(menus, "stats")));
    }

    static ConfigurationSection section(ConfigurationSection parent, String path) {
        return Objects.requireNonNull(parent.getConfigurationSection(path), "Missing configuration section " + parent.getCurrentPath() + "." + path);
    }

    public record TopModes(String title, int rows, List<String> selectedLore, List<String> otherLore, Map<String, TopModeEntry> entries) {

        static TopModes from(ConfigurationSection section) {
            Map<String, TopModeEntry> entries = new LinkedHashMap<>();
            ConfigurationSection configured = section(section, "entries");
            for (String mode : configured.getKeys(false)) {
                ConfigurationSection entry = section(configured, mode);
                entries.put(mode, new TopModeEntry(entry.getInt("slot"), entry.getString("title", mode), ItemBuilder.from(section(entry, "item"))));
            }
            return new TopModes(section.getString("title", ""), section.getInt("rows", 4), section.getStringList("selected-lore"), section.getStringList("other-lore"), entries);
        }
    }

    public record TopModeEntry(int slot, String title, ItemBuilder item) {
    }

    public record Stats(String title, int rows, MenuSlot general, List<String> lore, Map<String, MenuSlot> entries) {

        static Stats from(ConfigurationSection section) {
            Map<String, MenuSlot> entries = new LinkedHashMap<>();
            ConfigurationSection configured = section(section, "entries");
            for (String mode : configured.getKeys(false)) {
                entries.put(mode, MenuSlot.from(section(configured, mode)));
            }
            return new Stats(section.getString("title", ""), section.getInt("rows", 6), MenuSlot.from(section(section, "general")), section.getStringList("lore"), entries);
        }
    }
}

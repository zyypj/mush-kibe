package br.com.muxe.minigame.duels.lobby.mission;

import br.com.muxe.minigame.api.cosmetic.menu.MenuSlot;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import org.bukkit.configuration.ConfigurationSection;

public record MissionFilterSettings(MenuSlot button, String selected, String separator, String everyMode, String title, int rows, String name,
                                    List<String> add, List<String> remove, MenuSlot back) {

    public MissionFilterSettings {
        add = List.copyOf(add);
        remove = List.copyOf(remove);
    }

    public static MissionFilterSettings from(ConfigurationSection section) {
        return new MissionFilterSettings(MenuSlot.from(required(section, "button")), section.getString("selected", "&a{family}"),
            section.getString("separator", "&7, "), section.getString("every-mode", ""), section.getString("title", ""), section.getInt("rows", 5),
            section.getString("name", "&a{family}"), section.getStringList("add"), section.getStringList("remove"), MenuSlot.from(required(section, "back")));
    }

    public String selectedText(List<String> families, Function<String, String> names) {
        if (families.isEmpty()) {
            return everyMode;
        }
        return String.join(separator, families.stream().map(family -> selected.replace("{family}", names.apply(family))).toList());
    }

    private static ConfigurationSection required(ConfigurationSection section, String path) {
        return Objects.requireNonNull(section.getConfigurationSection(path), "Missing configuration section " + section.getCurrentPath() + "." + path);
    }
}

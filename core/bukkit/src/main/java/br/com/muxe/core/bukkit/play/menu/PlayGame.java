package br.com.muxe.core.bukkit.play.menu;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.bukkit.configuration.ConfigurationSection;

public record PlayGame(String id, String mapPermission, String topKey, TopLines top, Map<String, ModeText> modes, ItemBuilder back,
                       Map<String, PlayMenu> menus, MapsMenu maps) {

    public static final String MODE = "{mode}";

    public PlayGame {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(mapPermission, "mapPermission");
        Objects.requireNonNull(topKey, "topKey");
        modes = Collections.unmodifiableMap(new LinkedHashMap<>(modes));
        menus = Collections.unmodifiableMap(new LinkedHashMap<>(menus));
    }

    static PlayGame from(String id, ConfigurationSection section) {
        Map<String, ModeText> modes = new LinkedHashMap<>();
        ConfigurationSection configuredModes = section.getConfigurationSection("modes");
        if (configuredModes != null) {
            for (String mode : configuredModes.getKeys(false)) {
                String name = configuredModes.getString(mode + ".name", mode);
                modes.put(mode, new ModeText(name, configuredModes.getString(mode + ".variant", name)));
            }
        }
        Map<String, PlayButton.Template> templates = new LinkedHashMap<>();
        ConfigurationSection configuredTemplates = section.getConfigurationSection("templates");
        if (configuredTemplates != null) {
            for (String template : configuredTemplates.getKeys(false)) {
                templates.put(template, PlayButton.Template.from(PlaySettings.required(configuredTemplates, template)));
            }
        }
        Map<String, PlayMenu> menus = new LinkedHashMap<>();
        ConfigurationSection configuredMenus = PlaySettings.required(section, "menus");
        for (String menu : configuredMenus.getKeys(false)) {
            menus.put(menu, PlayMenu.from(PlaySettings.required(configuredMenus, menu), templates));
        }
        return new PlayGame(id, section.getString("map-permission", "muxe." + id + ".map-select"), section.getString("top-key", MODE),
            TopLines.from(section.getConfigurationSection("top")), modes, ItemBuilder.from(PlaySettings.required(section, "back")), menus,
            MapsMenu.from(PlaySettings.required(section, "maps")));
    }

    public Optional<PlayMenu> menu(String id) {
        return Optional.ofNullable(menus.get(id));
    }

    public String modeName(String mode) {
        ModeText text = modes.get(mode);
        return text == null ? mode : text.name();
    }

    public String variant(String mode) {
        ModeText text = modes.get(mode);
        return text == null ? mode : text.variant();
    }

    public String topKeyOf(String mode) {
        return topKey.replace(MODE, mode);
    }

    public Set<String> modesOf(String menu) {
        Set<String> found = new LinkedHashSet<>();
        menu(menu).ifPresent(shown -> shown.buttons().values().stream()
            .filter(button -> button.action() == PlayAction.PLAY && !button.mode().isBlank())
            .forEach(button -> found.add(button.mode())));
        return found;
    }
}

package br.com.muxe.core.bukkit.play.menu;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;
import org.bukkit.configuration.ConfigurationSection;

public record PlayMenu(String title, int rows, OptionalInt backSlot, Map<String, PlayButton> buttons) {

    public PlayMenu {
        Objects.requireNonNull(title, "title");
        buttons = Collections.unmodifiableMap(new LinkedHashMap<>(buttons));
    }

    static PlayMenu from(ConfigurationSection section, Map<String, PlayButton.Template> templates) {
        ConfigurationSection configured = PlaySettings.required(section, "buttons");
        Map<String, PlayButton> buttons = new LinkedHashMap<>();
        for (String id : configured.getKeys(false)) {
            buttons.put(id, PlayButton.from(PlaySettings.required(configured, id), templates));
        }
        return new PlayMenu(section.getString("title", ""), section.getInt("rows", 3),
            section.isInt("back-slot") ? OptionalInt.of(section.getInt("back-slot")) : OptionalInt.empty(), buttons);
    }
}

package br.com.muxe.minigame.api.settings;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.configuration.ConfigurationSection;

public record BoardVariant(String title, List<String> playing) {

    public BoardVariant {
        playing = List.copyOf(playing);
    }

    public static Map<String, BoardVariant> all(ConfigurationSection section) {
        Map<String, BoardVariant> variants = new LinkedHashMap<>();
        if (section == null) {
            return variants;
        }
        for (String id : section.getKeys(false)) {
            ConfigurationSection variant = section.getConfigurationSection(id);
            if (variant != null) {
                variants.put(id, new BoardVariant(variant.getString("title", ""), variant.getStringList("playing")));
            }
        }
        return variants;
    }
}

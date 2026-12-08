package br.com.muxe.minigame.duels.lobby;

import java.util.List;
import org.bukkit.configuration.ConfigurationSection;

public record LobbyScoreboardSettings(String title, List<String> lines, List<String> familyLines, List<String> defaultFamilies, int shownFamilies) {

    public static final String FAMILIES = "{families}";

    public LobbyScoreboardSettings {
        lines = List.copyOf(lines);
        familyLines = List.copyOf(familyLines);
        defaultFamilies = List.copyOf(defaultFamilies);
    }

    public static LobbyScoreboardSettings from(ConfigurationSection section) {
        return new LobbyScoreboardSettings(
            section.getString("title", ""),
            section.getStringList("lines"),
            section.getStringList("family-lines"),
            section.getStringList("default-families"),
            section.getInt("shown-families", 2)
        );
    }
}

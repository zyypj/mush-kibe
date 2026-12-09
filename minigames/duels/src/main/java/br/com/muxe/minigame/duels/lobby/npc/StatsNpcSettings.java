package br.com.muxe.minigame.duels.lobby.npc;

import br.com.muxe.minigame.api.lobby.Spot;
import java.util.List;
import java.util.Objects;
import org.bukkit.configuration.ConfigurationSection;

public record StatsNpcSettings(Spot spot, List<String> lines) {

    public StatsNpcSettings {
        Objects.requireNonNull(spot, "spot");
        lines = List.copyOf(lines);
    }

    public static StatsNpcSettings from(ConfigurationSection section) {
        Objects.requireNonNull(section, "Missing configuration section lobby.stats-npc");
        ConfigurationSection location = Objects.requireNonNull(section.getConfigurationSection("location"), "Missing lobby.stats-npc.location");
        return new StatsNpcSettings(Spot.from(location), section.getStringList("lines"));
    }
}

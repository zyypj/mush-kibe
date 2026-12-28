package br.com.muxe.minigame.api.settings;

import br.com.muxe.minigame.engine.match.StartCountdown;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bukkit.configuration.ConfigurationSection;

public record StartLength(int atMinimum, int whenFull) {

    public static final StartLength STANDARD = new StartLength(StartCountdown.AT_MINIMUM, StartCountdown.WHEN_FULL);

    public StartLength {
        if (whenFull < 1 || atMinimum < whenFull) {
            throw new IllegalArgumentException("Invalid countdown " + atMinimum + "/" + whenFull);
        }
    }

    public static StartLength from(ConfigurationSection section) {
        if (section == null) {
            return STANDARD;
        }
        int atMinimum = section.getInt("seconds", STANDARD.atMinimum());
        int whenFull = section.getInt("full-seconds", Math.min(atMinimum, STANDARD.whenFull()));
        return new StartLength(atMinimum, whenFull);
    }

    public static Map<String, StartLength> modes(ConfigurationSection section) {
        Map<String, StartLength> lengths = new LinkedHashMap<>();
        if (section != null) {
            section.getKeys(false).forEach(mode -> lengths.put(mode, from(section.getConfigurationSection(mode))));
        }
        return lengths;
    }
}

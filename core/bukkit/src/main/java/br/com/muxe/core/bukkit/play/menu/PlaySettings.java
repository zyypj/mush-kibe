package br.com.muxe.core.bukkit.play.menu;

import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.configuration.ConfigurationSection;

public record PlaySettings(Duration topRefresh, Map<String, PlayGame> games) {

    public static final Duration DEFAULT_TOP_REFRESH = Duration.ofSeconds(60);
    public static final PlaySettings EMPTY = new PlaySettings(DEFAULT_TOP_REFRESH, Map.of());

    public PlaySettings {
        Objects.requireNonNull(topRefresh, "topRefresh");
        games = Collections.unmodifiableMap(new LinkedHashMap<>(games));
    }

    public static PlaySettings from(ConfigurationSection section) {
        if (section == null) {
            return EMPTY;
        }
        Map<String, PlayGame> games = new LinkedHashMap<>();
        ConfigurationSection configured = section.getConfigurationSection("games");
        if (configured != null) {
            for (String game : configured.getKeys(false)) {
                games.put(game.toLowerCase(Locale.ROOT), PlayGame.from(game.toLowerCase(Locale.ROOT), required(configured, game)));
            }
        }
        return new PlaySettings(Duration.ofSeconds(Math.max(1, section.getLong("tops.refresh-seconds", DEFAULT_TOP_REFRESH.toSeconds()))), games);
    }

    public Optional<PlayGame> game(String id) {
        return Optional.ofNullable(games.get(id.toLowerCase(Locale.ROOT)));
    }

    static ConfigurationSection required(ConfigurationSection parent, String path) {
        return Objects.requireNonNull(parent.getConfigurationSection(path), "Missing configuration section " + parent.getCurrentPath() + "." + path);
    }
}

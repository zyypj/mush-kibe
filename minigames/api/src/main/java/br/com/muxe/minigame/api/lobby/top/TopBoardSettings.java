package br.com.muxe.minigame.api.lobby.top;

import br.com.muxe.minigame.api.lobby.Spot;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.configuration.ConfigurationSection;

public record TopBoardSettings(String id, String category, String title, Spot spot, List<String> periods, boolean modes, int pages, Optional<String> header) {

    public TopBoardSettings {
        if (periods.isEmpty()) {
            throw new IllegalArgumentException("The top " + id + " needs at least one period");
        }
        periods = List.copyOf(periods);
        if (pages < 1 || pages > TopState.PAGES) {
            throw new IllegalArgumentException("The top " + id + " needs between 1 and " + TopState.PAGES + " pages");
        }
    }

    public TopBoardSettings(String id, String category, String title, Spot spot, List<String> periods, boolean modes) {
        this(id, category, title, spot, periods, modes, TopState.PAGES, Optional.empty());
    }

    public static List<TopBoardSettings> from(ConfigurationSection boards) {
        List<TopBoardSettings> all = new ArrayList<>();
        for (String id : boards.getKeys(false)) {
            ConfigurationSection board = Objects.requireNonNull(boards.getConfigurationSection(id), "Missing top " + id);
            List<String> periods = board.getStringList("periods").stream().map(TopBoardSettings::key).toList();
            all.add(new TopBoardSettings(id, key(board.getString("category", "")), board.getString("title", ""),
                Spot.from(Objects.requireNonNull(board.getConfigurationSection("location"), "Missing location of top " + id)), periods, board.getBoolean("modes", true),
                board.getInt("pages", TopState.PAGES), Optional.ofNullable(board.getString("header"))));
        }
        return all;
    }

    static String key(String name) {
        return name.trim().toUpperCase(Locale.ROOT);
    }
}

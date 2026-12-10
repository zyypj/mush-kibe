package br.com.muxe.core.bukkit.play.menu;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record Arrival(String game, String action, String value, String menu, Optional<String> mode) {

    public static final String SEPARATOR = "\n";
    private static final int PARTS = 5;

    public Arrival {
        Objects.requireNonNull(game, "game");
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(menu, "menu");
        Objects.requireNonNull(mode, "mode");
        for (String part : List.of(game, action, value, menu, mode.orElse(""))) {
            if (part.contains(SEPARATOR)) {
                throw new IllegalArgumentException("An arrival cannot hold a line break");
            }
        }
    }

    public String encode() {
        return String.join(SEPARATOR, game, action, value, menu, mode.orElse(""));
    }

    public static Optional<Arrival> decode(String encoded) {
        String[] parts = encoded.split(SEPARATOR, -1);
        if (parts.length != PARTS || parts[0].isBlank() || parts[1].isBlank()) {
            return Optional.empty();
        }
        return Optional.of(new Arrival(parts[0], parts[1], parts[2], parts[3], parts[4].isEmpty() ? Optional.empty() : Optional.of(parts[4])));
    }
}

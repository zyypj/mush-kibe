package br.com.muxe.core.bukkit.play.menu;

import java.util.Objects;
import java.util.Optional;

public record MenuTarget(String menu, Optional<String> mode) {

    public static final char SEPARATOR = ':';

    public MenuTarget {
        Objects.requireNonNull(menu, "menu");
        Objects.requireNonNull(mode, "mode");
    }

    public static MenuTarget parse(String value) {
        String trimmed = value.strip();
        int separator = trimmed.indexOf(SEPARATOR);
        if (separator < 0) {
            return new MenuTarget(trimmed, Optional.empty());
        }
        String mode = trimmed.substring(separator + 1).strip();
        return new MenuTarget(trimmed.substring(0, separator).strip(), mode.isEmpty() ? Optional.empty() : Optional.of(mode));
    }
}

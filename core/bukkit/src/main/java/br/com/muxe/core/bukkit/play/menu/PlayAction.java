package br.com.muxe.core.bukkit.play.menu;

import java.util.Locale;

public enum PlayAction {
    PLAY,
    MAPS,
    MENU,
    GAME,
    SOON,
    CUSTOM,
    NONE;

    public static PlayAction parse(String value) {
        return value == null || value.isBlank() ? NONE : valueOf(value.trim().toUpperCase(Locale.ROOT));
    }
}

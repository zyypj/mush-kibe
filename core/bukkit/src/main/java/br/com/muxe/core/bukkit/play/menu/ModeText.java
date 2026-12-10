package br.com.muxe.core.bukkit.play.menu;

import java.util.Objects;

public record ModeText(String name, String variant) {

    public ModeText {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(variant, "variant");
    }
}

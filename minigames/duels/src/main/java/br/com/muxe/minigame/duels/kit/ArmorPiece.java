package br.com.muxe.minigame.duels.kit;

import java.util.Locale;
import java.util.Optional;

public enum ArmorPiece {
    HELMET,
    CHESTPLATE,
    LEGGINGS,
    BOOTS;

    public static Optional<ArmorPiece> find(String id) {
        for (ArmorPiece piece : values()) {
            if (piece.name().equalsIgnoreCase(id.trim())) {
                return Optional.of(piece);
            }
        }
        return Optional.empty();
    }

    public static Optional<ArmorPiece> ofMaterial(String material) {
        String name = material.toUpperCase(Locale.ROOT);
        for (ArmorPiece piece : values()) {
            if (name.endsWith("_" + piece.name())) {
                return Optional.of(piece);
            }
        }
        return Optional.empty();
    }
}

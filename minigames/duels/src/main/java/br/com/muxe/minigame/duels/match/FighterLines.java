package br.com.muxe.minigame.duels.match;

import java.util.List;
import java.util.OptionalInt;
import java.util.stream.Collectors;

public final class FighterLines {

    public static final String SEPARATOR = "\n";

    private FighterLines() {
    }

    public static String of(List<Fighter> fighters, String format) {
        return fighters.stream()
            .map(fighter -> format.replace("{player}", fighter.name()).replace("{ping}", fighter.ping().isPresent() ? String.valueOf(fighter.ping().getAsInt()) : "?"))
            .collect(Collectors.joining(SEPARATOR));
    }

    public record Fighter(String name, OptionalInt ping) {
    }
}

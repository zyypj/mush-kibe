package br.com.muxe.core.bukkit.play.menu;

import br.com.muxe.core.bukkit.credit.CreditFormat;
import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.core.common.play.domain.PlayTopEntry;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

public final class PlayRenderer {

    public static final String TOP = "{top}";
    public static final int MAX_AMOUNT = 64;

    private PlayRenderer() {
    }

    public interface Counts {

        int modes(Set<String> modes);

        int group(String group);
    }

    @FunctionalInterface
    public interface Tops {

        List<PlayTopEntry> of(String key);
    }

    public record Icon(int slot, ItemBuilder item, PlayButton button) {
    }

    public static String title(PlayGame game, PlayMenu menu, Optional<String> mode) {
        return mode.map(shown -> menu.title().replace(PlayGame.MODE, game.modeName(shown))).orElse(menu.title());
    }

    public static Set<String> topKeys(PlayGame game, PlayMenu menu, Optional<String> mode) {
        Set<String> keys = new LinkedHashSet<>();
        for (PlayButton button : menu.buttons().values()) {
            if (shows(button.item(), TOP)) {
                topKey(game, button, mode).ifPresent(keys::add);
            }
        }
        return keys;
    }

    public static List<Icon> icons(PlayGame game, PlayMenu menu, Optional<String> mode, Counts counts, Tops tops, Function<UUID, String> colors) {
        List<Icon> icons = new ArrayList<>(menu.buttons().size());
        for (PlayButton button : menu.buttons().values()) {
            icons.add(new Icon(button.slot(), icon(game, button, mode, counts, tops, colors), button));
        }
        return icons;
    }

    public static ItemBuilder icon(PlayGame game, PlayButton button, Optional<String> mode, Counts counts, Tops tops, Function<UUID, String> colors) {
        String shown = button.modeOr(mode);
        int players = players(game, button, mode, counts);
        List<String> top = game.top().render(topKey(game, button, mode).map(tops::of).orElse(List.of()), colors);
        String modeName = shown.isBlank() ? "" : game.modeName(shown);
        String variant = shown.isBlank() ? "" : game.variant(shown);
        String count = CreditFormat.format(players);
        ItemBuilder item = button.item();
        List<String> lore = new ArrayList<>();
        for (String line : item.lore()) {
            if (line.trim().equals(TOP)) {
                lore.addAll(top);
            } else {
                lore.add(fill(line, modeName, variant, count));
            }
        }
        item = item.name(item.name() == null ? null : fill(item.name(), modeName, variant, count)).lore(lore);
        return button.amountPlayers() ? item.amount(amount(players)) : item;
    }

    public static int players(PlayGame game, PlayButton button, Optional<String> mode, Counts counts) {
        String shown = button.modeOr(mode);
        return switch (button.action()) {
            case PLAY, MAPS -> shown.isBlank() ? 0 : counts.modes(Set.of(shown));
            case MENU -> button.mode().isBlank() ? counts.modes(game.modesOf(button.menu())) : counts.modes(Set.of(button.mode()));
            case GAME -> counts.group(button.group());
            case SOON, CUSTOM, NONE -> 0;
        };
    }

    public static int amount(int players) {
        return Math.max(1, Math.min(MAX_AMOUNT, players));
    }

    static Optional<String> topKey(PlayGame game, PlayButton button, Optional<String> mode) {
        if (!button.top().isBlank()) {
            return Optional.of(button.top());
        }
        String shown = button.modeOr(mode);
        return button.action() == PlayAction.PLAY && !shown.isBlank() ? Optional.of(game.topKeyOf(shown)) : Optional.empty();
    }

    private static boolean shows(ItemBuilder item, String placeholder) {
        return item.lore().stream().anyMatch(line -> line.trim().equals(placeholder));
    }

    private static String fill(String text, String mode, String variant, String players) {
        return text.replace(PlayGame.MODE, mode).replace("{variant}", variant).replace("{players}", players);
    }
}

package br.com.muxe.minigame.duels.lobby.menu;

import br.com.muxe.core.common.stats.domain.DuelsLevels;
import br.com.muxe.minigame.duels.preferences.domain.DuelPreferences;
import br.com.muxe.minigame.duels.stats.domain.DuelStats;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.IntFunction;

public final class MenuTexts {

    public static final int BAR_SIZE = 12;
    public static final String BAR_PIECE = "▮";

    private MenuTexts() {
    }

    public static String bar(DuelsLevels.Progress progress) {
        int filled = (int) Math.min(BAR_SIZE, Math.floor(progress.fraction() * BAR_SIZE));
        StringBuilder bar = new StringBuilder();
        if (filled > 0) {
            bar.append("&a").append(BAR_PIECE.repeat(filled));
        }
        if (filled < BAR_SIZE) {
            bar.append("&7").append(BAR_PIECE.repeat(BAR_SIZE - filled));
        }
        return bar.toString();
    }

    public static List<String> ranked(DuelStats stats, List<String> order) {
        return order.stream()
            .sorted(Comparator.comparingLong((String family) -> stats.family(family).xp()).reversed().thenComparingInt(order::indexOf))
            .toList();
    }

    public static List<String> top(List<String> lines, DuelStats stats, List<String> order, Function<String, String> names, IntFunction<String> badges) {
        List<String> ranked = ranked(stats, order);
        List<String> top = new ArrayList<>();
        for (int index = 0; index < lines.size() && index < ranked.size(); index++) {
            String family = ranked.get(index);
            top.add(lines.get(index).replace("{family}", names.apply(family))
                .replace("{level}", badges.apply(DuelsLevels.of(stats.family(family).xp()).level())));
        }
        return top;
    }

    public static List<String> levelLore(List<String> lore, long xp, IntFunction<String> badges) {
        DuelsLevels.Progress progress = DuelsLevels.of(xp);
        return lore.stream().map(line -> line.replace("{level}", badges.apply(progress.level()))
            .replace("{bar}", bar(progress))
            .replace("{into}", Long.toString(progress.into()))
            .replace("{needed}", Long.toString(progress.needed()))).toList();
    }

    public static List<String> expand(List<String> lines, String placeholder, List<String> replacement) {
        List<String> expanded = new ArrayList<>();
        for (String line : lines) {
            if (line.equals(placeholder)) {
                expanded.addAll(replacement);
            } else {
                expanded.add(line);
            }
        }
        return expanded;
    }

    public static List<String> replace(List<String> lines, Map<String, String> values) {
        return lines.stream().map(line -> {
            String replaced = line;
            for (Map.Entry<String, String> value : values.entrySet()) {
                replaced = replaced.replace(value.getKey(), value.getValue());
            }
            return replaced;
        }).toList();
    }

    public static List<String> pingRanges(DuelsMenuSettings.Ping ping, int selected) {
        List<String> lines = new ArrayList<>();
        for (int range : ping.names().keySet()) {
            String format = range == selected ? ping.selectedLine() : ping.line();
            lines.add(format.replace("{name}", ping.name(range)));
        }
        return lines;
    }

    public static List<String> toggleLore(DuelsMenuSettings.Preferences settings, List<String> lore, boolean value) {
        return replace(lore, Map.of(
            "{value}", value ? settings.enabled() : settings.disabled(),
            "{click}", value ? settings.disableClick() : settings.enableClick()
        ));
    }

    public static boolean pingOn(DuelPreferences preferences) {
        return preferences.pingRange() > 0;
    }
}

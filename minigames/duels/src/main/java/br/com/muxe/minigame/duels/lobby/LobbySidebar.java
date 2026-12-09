package br.com.muxe.minigame.duels.lobby;

import br.com.muxe.core.bukkit.credit.CreditFormat;
import br.com.muxe.core.bukkit.scoreboard.SidebarContent;
import br.com.muxe.core.common.stats.domain.DuelsLevels;
import br.com.muxe.minigame.duels.stats.domain.DuelCounters;
import br.com.muxe.minigame.duels.stats.domain.DuelStats;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.IntFunction;

public final class LobbySidebar {

    private LobbySidebar() {
    }

    public static SidebarContent content(LobbyScoreboardSettings settings, DuelStats stats, List<String> families, Function<String, String> familyNames,
                                         IntFunction<String> badges, long players) {
        List<String> lines = new ArrayList<>();
        for (String line : settings.lines()) {
            if (line.trim().equals(LobbyScoreboardSettings.FAMILIES)) {
                for (String family : strongest(settings, stats, families)) {
                    DuelCounters counters = stats.family(family);
                    String badge = badges.apply(DuelsLevels.of(counters.xp()).level());
                    settings.familyLines().forEach(familyLine -> lines.add(familyLine
                        .replace("{family}", familyNames.apply(family))
                        .replace("{level}", badge)
                        .replace("{wins}", CreditFormat.format(counters.wins()))
                        .replace("{winstreak}", CreditFormat.format(counters.winstreak()))));
                }
                continue;
            }
            lines.add(line.replace("{players}", CreditFormat.format(players)));
        }
        return new SidebarContent(settings.title(), lines);
    }

    public static List<String> strongest(LobbyScoreboardSettings settings, DuelStats stats, List<String> families) {
        List<String> chosen = new ArrayList<>(families.stream()
            .filter(family -> stats.family(family).xp() > 0 || stats.family(family).games() > 0)
            .sorted(Comparator.comparingLong((String family) -> stats.family(family).xp()).reversed()
                .thenComparingLong(family -> -stats.family(family).wins())
                .thenComparingInt(family -> order(settings, families, family)))
            .limit(settings.shownFamilies())
            .toList());
        for (String fallback : settings.defaultFamilies()) {
            if (chosen.size() >= settings.shownFamilies()) {
                break;
            }
            if (families.contains(fallback) && !chosen.contains(fallback)) {
                chosen.add(fallback);
            }
        }
        return chosen;
    }

    private static int order(LobbyScoreboardSettings settings, List<String> families, String family) {
        int index = settings.defaultFamilies().indexOf(family);
        return index < 0 ? settings.defaultFamilies().size() + families.indexOf(family) : index;
    }
}

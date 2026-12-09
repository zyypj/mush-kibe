package br.com.muxe.minigame.duels.lobby;

import br.com.muxe.core.bukkit.api.MuxeCore;
import br.com.muxe.core.bukkit.stats.LevelBadges;
import br.com.muxe.core.common.stats.domain.DuelsLevels;
import br.com.muxe.minigame.api.lobby.top.TopEntry;
import br.com.muxe.minigame.api.lobby.top.TopSource;
import br.com.muxe.minigame.duels.stats.application.query.FindDuelTopQuery;
import br.com.muxe.minigame.duels.stats.domain.StatsPeriod;
import br.com.muxe.minigame.duels.stats.domain.StatsScope;
import br.com.muxe.minigame.duels.stats.domain.TopCategory;
import java.util.function.LongFunction;

public final class DuelsTops {

    public static final String MODE_PREFIX = "modo:";

    private DuelsTops() {
    }

    public static String modeKey(String mode) {
        return MODE_PREFIX + mode;
    }

    public static FindDuelTopQuery query(String category, String target, String period, int limit) {
        boolean mode = target.startsWith(MODE_PREFIX);
        return new FindDuelTopQuery(TopCategory.valueOf(category), mode ? StatsScope.MODE : StatsScope.FAMILY, mode ? target.substring(MODE_PREFIX.length()) : target,
            StatsPeriod.valueOf(period), limit);
    }

    public static TopSource source(MuxeCore core) {
        return (category, target, period, limit) -> core.queries().ask(query(category, target, period, limit))
            .thenApply(entries -> entries.stream()
                .map(entry -> new TopEntry(entry.position(), entry.playerId(), entry.name(), entry.value(), entry.value()))
                .toList());
    }

    public static LongFunction<String> levels(LevelBadges badges) {
        return xp -> badges.of(DuelsLevels.of(xp).level());
    }
}

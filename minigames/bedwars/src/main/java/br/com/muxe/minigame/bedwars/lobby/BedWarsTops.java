package br.com.muxe.minigame.bedwars.lobby;

import br.com.muxe.core.bukkit.api.MuxeCore;
import br.com.muxe.core.bukkit.stats.LevelBadges;
import br.com.muxe.core.common.stats.domain.BedWarsLevels;
import br.com.muxe.minigame.api.lobby.top.TopEntry;
import br.com.muxe.minigame.api.lobby.top.TopSource;
import br.com.muxe.minigame.bedwars.stats.application.query.FindTopQuery;
import br.com.muxe.minigame.bedwars.stats.domain.StatsPeriod;
import br.com.muxe.minigame.bedwars.stats.domain.TopCategory;
import java.util.function.LongFunction;

public final class BedWarsTops {

    private BedWarsTops() {
    }

    public static TopSource source(MuxeCore core) {
        return (category, mode, period, limit) -> core.queries()
            .ask(new FindTopQuery(TopCategory.valueOf(category), mode, StatsPeriod.valueOf(period), Math.min(limit, FindTopQuery.MAX_LIMIT)))
            .thenApply(entries -> entries.stream()
                .map(entry -> new TopEntry(entry.position(), entry.playerId(), entry.name(), entry.value(), entry.totalXp()))
                .toList());
    }

    public static LongFunction<String> levels(LevelBadges badges) {
        return xp -> badges.of(BedWarsLevels.progress(Math.max(0, xp)).level());
    }
}

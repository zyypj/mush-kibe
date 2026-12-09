package br.com.muxe.minigame.duels.mission;

import br.com.muxe.core.common.mission.domain.Mission;
import br.com.muxe.core.common.mission.domain.MissionRewards;
import br.com.muxe.minigame.duels.stats.domain.DuelsStatsRepository;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class DuelsMissionRewards implements MissionRewards {

    private final DuelsStatsRepository stats;
    private final ZoneId zone;

    public DuelsMissionRewards(DuelsStatsRepository stats, ZoneId zone) {
        this.stats = stats;
        this.zone = zone;
    }

    @Override
    public void grant(UUID playerId, List<Mission> completed, Instant at) {
        for (Mission mission : completed) {
            if (mission.xp() <= 0) {
                continue;
            }
            Optional<String> family = DuelsGoal.family(mission.goal().id());
            if (family.isPresent()) {
                stats.addXp(playerId, family.get(), mission.xp(), at, zone);
            } else {
                stats.storeXp(playerId, mission.xp(), at);
            }
        }
    }
}

package br.com.muxe.minigame.duels.mission;

import br.com.muxe.core.common.mission.domain.Mission;
import br.com.muxe.core.common.mission.domain.MissionFilter;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.minigame.duels.preferences.domain.DuelPreferences;
import br.com.muxe.minigame.duels.preferences.domain.DuelPreferencesRepository;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;

public final class MissionModesFilter implements MissionFilter {

    private final DuelPreferencesRepository preferences;
    private final Transactions transactions;
    private final Function<UUID, Optional<DuelPreferences>> loaded;

    public MissionModesFilter(DuelPreferencesRepository preferences, Transactions transactions, Function<UUID, Optional<DuelPreferences>> loaded) {
        this.preferences = preferences;
        this.transactions = transactions;
        this.loaded = loaded;
    }

    @Override
    public Predicate<Mission> of(UUID playerId) {
        DuelPreferences chosen = loaded.apply(playerId)
            .or(() -> transactions.readOnly("duels.missions.modes", () -> preferences.find(playerId)))
            .orElse(DuelPreferences.DEFAULTS);
        return allows(chosen);
    }

    public static Predicate<Mission> allows(DuelPreferences chosen) {
        return mission -> DuelsGoal.family(mission.goal().id()).map(chosen::missionMode).orElse(true);
    }
}

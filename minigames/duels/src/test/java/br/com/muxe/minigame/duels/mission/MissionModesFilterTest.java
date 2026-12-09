package br.com.muxe.minigame.duels.mission;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.common.mission.domain.Mission;
import br.com.muxe.core.common.mission.domain.MissionCadence;
import br.com.muxe.core.common.mission.domain.MissionGoal;
import br.com.muxe.core.common.testing.DirectTransactions;
import br.com.muxe.minigame.duels.kit.KitLayout;
import br.com.muxe.minigame.duels.preferences.domain.DuelPreferences;
import br.com.muxe.minigame.duels.preferences.domain.DuelPreferencesRepository;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class MissionModesFilterTest {

    private static final Mission BRIDGE = new Mission("the_bridge-bingo", MissionCadence.DAILY, DuelsGoal.GOALS.goal("the_bridge"), 25, 200, 0);
    private static final Mission SUMO = new Mission("sumo-vitorioso", MissionCadence.DAILY, DuelsGoal.WINS.goal("sumo"), 5, 200, 0);
    private static final Mission ANY = new Mission("fanatico", MissionCadence.WEEKLY, DuelsGoal.MINUTES.goal(DuelsGoal.ANY), 25, 500, 15);
    private static final Mission PATH = new Mission("complecionista", MissionCadence.CREDIT_PATH, MissionGoal.WEEKLY_MISSIONS, 5, 0, 15);

    private final Map<UUID, DuelPreferences> saved = new HashMap<>();
    private final Map<UUID, DuelPreferences> loaded = new HashMap<>();
    private final MissionModesFilter filter = new MissionModesFilter(new SavedPreferences(), new DirectTransactions(),
        player -> Optional.ofNullable(loaded.get(player)));

    @Test
    void onlyTheChosenModesAndTheGeneralMissionsAreAllowed() {
        UUID player = UUID.randomUUID();
        loaded.put(player, DuelPreferences.DEFAULTS.toggleMissionMode("the_bridge"));

        assertThat(filter.of(player)).accepts(BRIDGE, ANY, PATH).rejects(SUMO);
    }

    @Test
    void thePreferencesInMemoryWinOverTheSavedOnes() {
        UUID player = UUID.randomUUID();
        saved.put(player, DuelPreferences.DEFAULTS.toggleMissionMode("the_bridge"));
        loaded.put(player, DuelPreferences.DEFAULTS.toggleMissionMode("sumo"));

        assertThat(filter.of(player)).accepts(SUMO).rejects(BRIDGE);
    }

    @Test
    void anOfflinePlayerUsesTheSavedChoiceAndANewPlayerGetsEveryMode() {
        UUID offline = UUID.randomUUID();
        saved.put(offline, DuelPreferences.DEFAULTS.toggleMissionMode("sumo"));

        assertThat(filter.of(offline)).accepts(SUMO).rejects(BRIDGE);
        assertThat(filter.of(UUID.randomUUID())).accepts(BRIDGE, SUMO, ANY);
    }

    private final class SavedPreferences implements DuelPreferencesRepository {

        @Override
        public Optional<DuelPreferences> find(UUID playerId) {
            return Optional.ofNullable(saved.get(playerId));
        }

        @Override
        public void save(UUID playerId, DuelPreferences preferences, Instant at) {
            saved.put(playerId, preferences);
        }

        @Override
        public Map<String, KitLayout> layouts(UUID playerId) {
            return Map.of();
        }

        @Override
        public void saveLayout(UUID playerId, String kit, KitLayout layout, Instant at) {
        }

        @Override
        public void removeLayout(UUID playerId, String kit) {
        }
    }
}

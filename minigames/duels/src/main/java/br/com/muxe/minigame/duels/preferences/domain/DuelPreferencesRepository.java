package br.com.muxe.minigame.duels.preferences.domain;

import br.com.muxe.minigame.duels.kit.KitLayout;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface DuelPreferencesRepository {

    Optional<DuelPreferences> find(UUID playerId);

    void save(UUID playerId, DuelPreferences preferences, Instant at);

    Map<String, KitLayout> layouts(UUID playerId);

    void saveLayout(UUID playerId, String kit, KitLayout layout, Instant at);

    void removeLayout(UUID playerId, String kit);
}

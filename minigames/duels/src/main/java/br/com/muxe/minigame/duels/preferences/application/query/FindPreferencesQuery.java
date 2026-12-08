package br.com.muxe.minigame.duels.preferences.application.query;

import br.com.muxe.core.common.cqrs.query.Query;
import br.com.muxe.minigame.duels.kit.KitLayout;
import br.com.muxe.minigame.duels.preferences.domain.DuelPreferences;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public record FindPreferencesQuery(UUID playerId) implements Query<FindPreferencesQuery.Found> {

    public FindPreferencesQuery {
        Objects.requireNonNull(playerId, "playerId");
    }

    public record Found(DuelPreferences preferences, Map<String, KitLayout> layouts) {

        public static final Found EMPTY = new Found(DuelPreferences.DEFAULTS, Map.of());

        public Found {
            layouts = Map.copyOf(layouts);
        }
    }
}

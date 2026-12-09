package br.com.muxe.core.common.mission.domain;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class MissionGames {

    private final Map<String, Game> games = new ConcurrentHashMap<>();

    public void register(String game, MissionCatalog catalog, MissionRewards rewards) {
        register(game, catalog, rewards, MissionFilter.ALL);
    }

    public void register(String game, MissionCatalog catalog, MissionRewards rewards, MissionFilter filter) {
        games.put(game, new Game(catalog, rewards, filter));
    }

    public Optional<Game> find(String game) {
        return Optional.ofNullable(games.get(game));
    }

    public record Game(MissionCatalog catalog, MissionRewards rewards, MissionFilter filter) {

        public List<Mission> active(UUID playerId, Instant at, ZoneId zone) {
            return catalog.active(playerId, at, zone, filter.of(playerId));
        }
    }
}

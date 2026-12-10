package br.com.muxe.core.bukkit.play.top;

import br.com.muxe.core.common.cqrs.query.QueryBus;
import br.com.muxe.core.common.play.application.query.FindPlayTopQuery;
import br.com.muxe.core.common.play.domain.PlayTopEntry;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class PlayTops {

    private final QueryBus queries;
    private final Clock clock;
    private final Duration refresh;
    private final Logger logger;
    private final Map<String, Cached> cache = new ConcurrentHashMap<>();

    public PlayTops(QueryBus queries, Clock clock, Duration refresh, Logger logger) {
        this.queries = queries;
        this.clock = clock;
        this.refresh = refresh;
        this.logger = logger;
    }

    public List<PlayTopEntry> of(String game, String key) {
        Cached cached = cache.get(id(game, key));
        return cached == null ? List.of() : cached.entries();
    }

    public CompletableFuture<Void> load(String game, Collection<String> keys, int limit) {
        if (limit < 1 || keys.isEmpty()) {
            return CompletableFuture.completedFuture(null);
        }
        Instant now = clock.instant();
        List<CompletableFuture<?>> loading = new ArrayList<>();
        for (String key : keys) {
            String id = id(game, key);
            Cached cached = cache.get(id);
            if (cached != null && cached.limit() >= limit && cached.loadedAt().plus(refresh).isAfter(now)) {
                continue;
            }
            loading.add(queries.ask(new FindPlayTopQuery(game, key, limit))
                .thenAccept(entries -> cache.put(id, new Cached(List.copyOf(entries), limit, now)))
                .exceptionally(error -> {
                    logger.log(Level.WARNING, "Could not load the " + key + " top of " + game, error);
                    return null;
                }));
        }
        return CompletableFuture.allOf(loading.toArray(CompletableFuture[]::new));
    }

    private static String id(String game, String key) {
        return game + '|' + key;
    }

    private record Cached(List<PlayTopEntry> entries, int limit, Instant loadedAt) {
    }
}

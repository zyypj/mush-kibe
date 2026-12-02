package br.com.muxe.core.common.playtime.application.query;

import br.com.muxe.core.common.cqrs.query.Query;
import java.time.Duration;
import java.util.Objects;
import java.util.UUID;

public record FindPlaytimeQuery(UUID playerId) implements Query<Duration> {

    public FindPlaytimeQuery {
        Objects.requireNonNull(playerId, "playerId");
    }
}

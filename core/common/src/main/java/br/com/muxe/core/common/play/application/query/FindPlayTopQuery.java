package br.com.muxe.core.common.play.application.query;

import br.com.muxe.core.common.cqrs.query.Query;
import br.com.muxe.core.common.play.domain.PlayTopEntry;
import java.util.List;
import java.util.Objects;

public record FindPlayTopQuery(String game, String key, int limit) implements Query<List<PlayTopEntry>> {

    public FindPlayTopQuery {
        Objects.requireNonNull(game, "game");
        Objects.requireNonNull(key, "key");
        if (limit < 1) {
            throw new IllegalArgumentException("A top needs at least one place");
        }
    }
}

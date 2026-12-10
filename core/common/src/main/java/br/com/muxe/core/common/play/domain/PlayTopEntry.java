package br.com.muxe.core.common.play.domain;

import java.util.Objects;
import java.util.UUID;

public record PlayTopEntry(UUID playerId, String name, long value) {

    public PlayTopEntry {
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(name, "name");
    }
}

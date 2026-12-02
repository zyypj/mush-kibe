package br.com.muxe.core.common.playtime.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public interface PlaytimeRepository {

    Duration find(UUID playerId);

    void add(UUID playerId, Duration played, Instant at);
}

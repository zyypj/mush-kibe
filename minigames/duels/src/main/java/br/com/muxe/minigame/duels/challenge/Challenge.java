package br.com.muxe.minigame.duels.challenge;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public record Challenge(UUID challenger, String challengerName, String mode, String arena, Instant sentAt) {

    public Challenge {
        Objects.requireNonNull(challenger, "challenger");
        Objects.requireNonNull(challengerName, "challengerName");
        Objects.requireNonNull(mode, "mode");
        Objects.requireNonNull(arena, "arena");
        Objects.requireNonNull(sentAt, "sentAt");
    }

    public Optional<String> wantedArena() {
        return arena.isBlank() ? Optional.empty() : Optional.of(arena);
    }
}

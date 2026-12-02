package br.com.muxe.core.bukkit.title;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

public record TitleValues(OptionalInt ping, Optional<String> clan, Duration played, Optional<Integer> since, Optional<String> medal) {

    public static final TitleValues EMPTY = new TitleValues(OptionalInt.empty(), Optional.empty(), Duration.ZERO, Optional.empty(), Optional.empty());

    public TitleValues {
        Objects.requireNonNull(ping, "ping");
        Objects.requireNonNull(clan, "clan");
        Objects.requireNonNull(played, "played");
        Objects.requireNonNull(since, "since");
        Objects.requireNonNull(medal, "medal");
    }
}

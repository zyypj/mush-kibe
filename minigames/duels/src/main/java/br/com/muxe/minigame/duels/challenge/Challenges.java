package br.com.muxe.minigame.duels.challenge;

import java.time.Clock;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class Challenges {

    public static final Duration EXPIRY = Duration.ofSeconds(60);

    private final Clock clock;
    private final Map<UUID, Map<String, Challenge>> received = new ConcurrentHashMap<>();

    public Challenges(Clock clock) {
        this.clock = clock;
    }

    public void receive(UUID target, Challenge challenge) {
        received.computeIfAbsent(target, key -> new ConcurrentHashMap<>()).put(key(challenge.challengerName()), challenge);
    }

    public Optional<Challenge> accept(UUID target, String challengerName) {
        Map<String, Challenge> own = received.get(target);
        if (own == null) {
            return Optional.empty();
        }
        Challenge challenge = own.remove(key(challengerName));
        if (own.isEmpty()) {
            received.remove(target, own);
        }
        if (challenge == null || !clock.instant().isBefore(challenge.sentAt().plus(EXPIRY))) {
            return Optional.empty();
        }
        return Optional.of(challenge);
    }

    public void forget(UUID target) {
        received.remove(target);
    }

    private static String key(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}

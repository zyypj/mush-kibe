package br.com.muxe.minigame.duels.challenge;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.common.testing.MutableClock;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ChallengesTest {

    private final MutableClock clock = MutableClock.startingAt("2026-12-08T20:00:00Z");
    private final Challenges challenges = new Challenges(clock);
    private final UUID target = UUID.randomUUID();
    private final Challenge fromRival = new Challenge(UUID.randomUUID(), "LoneRival", "the_bridge", "", clock.instant());

    @Test
    void aChallengeIsAcceptedOnceByTheChallengerNameInAnyCase() {
        challenges.receive(target, fromRival);

        assertThat(challenges.accept(target, "lonerival")).contains(fromRival);
        assertThat(challenges.accept(target, "LoneRival")).isEmpty();
    }

    @Test
    void aChallengeExpiresAfterSixtySeconds() {
        challenges.receive(target, fromRival);
        clock.advance(Duration.ofSeconds(59));
        Challenge again = new Challenge(UUID.randomUUID(), "Other", "sumo", "", clock.instant());
        challenges.receive(target, again);
        clock.advance(Duration.ofSeconds(1));

        assertThat(challenges.accept(target, "LoneRival")).isEmpty();
        assertThat(challenges.accept(target, "Other")).contains(again);
    }

    @Test
    void aPlayerWhoLeavesLosesTheChallengesTheyReceived() {
        challenges.receive(target, fromRival);
        challenges.forget(target);

        assertThat(challenges.accept(target, "LoneRival")).isEmpty();
    }

    @Test
    void aChosenMapIsKeptAndAnEmptyOneMeansAnyMap() {
        assertThat(fromRival.wantedArena()).isEmpty();
        assertThat(new Challenge(UUID.randomUUID(), "LoneRival", "sumo", "sumo_1", clock.instant()).wantedArena()).contains("sumo_1");
    }
}

package br.com.muxe.minigame.duels.stats.application;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.common.result.Result;
import br.com.muxe.core.common.testing.DirectTransactions;
import br.com.muxe.core.common.testing.MutableClock;
import br.com.muxe.minigame.duels.stats.application.command.RedeemStoredXpCommand;
import br.com.muxe.minigame.duels.stats.application.command.RedeemStoredXpHandler;
import br.com.muxe.minigame.duels.stats.application.command.StoreXpCommand;
import br.com.muxe.minigame.duels.stats.application.command.StoreXpHandler;
import java.time.ZoneId;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class StoredXpTest {

    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");
    private static final UUID PLAYER = UUID.randomUUID();

    private final InMemoryDuelsStatsRepository stats = new InMemoryDuelsStatsRepository();
    private final MutableClock clock = MutableClock.startingAt("2026-12-09T15:00:00Z");
    private final StoreXpHandler store = new StoreXpHandler(stats, new DirectTransactions(), clock);
    private final RedeemStoredXpHandler redeem = new RedeemStoredXpHandler(stats, new DirectTransactions(), clock, ZONE);

    @Test
    void redeemingMovesEveryStoredXpIntoTheChosenFamily() {
        store.handle(new StoreXpCommand(PLAYER, 4000));
        store.handle(new StoreXpCommand(PLAYER, 500));

        Result<Long> redeemed = redeem.handle(new RedeemStoredXpCommand(PLAYER, "sumo"));

        assertThat(redeemed.orElseThrow()).isEqualTo(4500);
        assertThat(stats.familyXp.get(PLAYER)).isEqualTo(Map.of("sumo", 4500L));
        assertThat(stats.storedXp(PLAYER)).isZero();
    }

    @Test
    void redeemingWithNothingStoredFailsAndAddsNothing() {
        Result<Long> redeemed = redeem.handle(new RedeemStoredXpCommand(PLAYER, "sumo"));

        assertThat(redeemed).isInstanceOfSatisfying(Result.Failure.class,
            failure -> assertThat(failure.problem().code()).isEqualTo(RedeemStoredXpCommand.NOTHING_STORED));
        assertThat(stats.familyXp).isEmpty();
    }
}

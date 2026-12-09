package br.com.muxe.minigame.duels.stats.infrastructure.postgres;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.common.account.domain.Account;
import br.com.muxe.core.common.account.infrastructure.postgres.PostgresAccountRepository;
import br.com.muxe.core.common.concurrent.MainThreadGuard;
import br.com.muxe.core.common.metrics.simple.SimpleMetricRegistry;
import br.com.muxe.core.common.persistence.database.Database;
import br.com.muxe.core.common.persistence.database.DatabaseConfig;
import br.com.muxe.core.common.persistence.migration.MigrationReport;
import br.com.muxe.core.common.persistence.migration.MigrationRunner;
import br.com.muxe.core.common.persistence.transaction.JdbcTransactions;
import br.com.muxe.minigame.duels.stats.domain.DuelCounters;
import br.com.muxe.minigame.duels.stats.domain.DuelOutcome;
import br.com.muxe.minigame.duels.stats.domain.DuelResult;
import br.com.muxe.minigame.duels.stats.domain.DuelStats;
import br.com.muxe.minigame.duels.stats.domain.StatsPeriod;
import br.com.muxe.minigame.duels.stats.domain.StatsScope;
import br.com.muxe.minigame.duels.stats.domain.TopCategory;
import br.com.muxe.minigame.duels.stats.domain.TopEntry;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Testcontainers(disabledWithoutDocker = true)
class PostgresDuelsStatsRepositoryIntegrationTest {

    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18-alpine");

    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");
    private static final Instant WEDNESDAY = Instant.parse("2026-11-04T15:00:00Z");

    private static Database database;
    private static JdbcTransactions transactions;
    private static MigrationReport migration;

    private final PostgresDuelsStatsRepository repository = new PostgresDuelsStatsRepository();
    private final String family = "f" + UUID.randomUUID().toString().substring(0, 8);

    @BeforeAll
    static void migrate() {
        DatabaseConfig config = new DatabaseConfig(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword(), 2, Duration.ofSeconds(5), true);
        database = Database.connect(config, "duels-test", new SimpleMetricRegistry());
        ClassLoader classLoader = PostgresDuelsStatsRepositoryIntegrationTest.class.getClassLoader();
        MigrationRunner migrations = new MigrationRunner(database.dataSource());
        migrations.migrate("core", classLoader);
        migration = migrations.migrate("duels", classLoader);
        transactions = new JdbcTransactions(database.dataSource(), MainThreadGuard.none(), new SimpleMetricRegistry());
    }

    @AfterAll
    static void close() {
        database.close();
    }

    @Test
    void migrationsCreateTheDuelsSchema() {
        assertThat(migration.schemaVersion()).isEqualTo("1");
    }

    @Test
    void recordingAddsUpTheFamilyAndModeRowsAndTracksTheWinstreak() {
        UUID player = UUID.randomUUID();

        record(outcome(player, "a", DuelResult.WIN, 30), WEDNESDAY);
        record(outcome(player, "b", DuelResult.WIN, 30), WEDNESDAY);
        record(outcome(player, "a", DuelResult.DRAW, 5), WEDNESDAY);
        record(outcome(player, "a", DuelResult.LOSS, 5), WEDNESDAY.plus(Duration.ofDays(1)));

        DuelStats totals = stats(player, StatsPeriod.TOTAL);
        DuelCounters familyTotal = totals.family(family);

        assertThat(familyTotal.games()).isEqualTo(4);
        assertThat(familyTotal.wins()).isEqualTo(2);
        assertThat(familyTotal.losses()).isEqualTo(1);
        assertThat(familyTotal.winstreak()).isZero();
        assertThat(familyTotal.bestWinstreak()).isEqualTo(2);
        assertThat(familyTotal.goals()).isEqualTo(8);
        assertThat(familyTotal.xp()).isEqualTo(70);
        assertThat(totals.mode(family + "a").games()).isEqualTo(3);
        assertThat(totals.mode(family + "b").wins()).isEqualTo(1);
        assertThat(stats(player, StatsPeriod.WEEKLY).family(family).games()).isEqualTo(4);
        assertThat(stats(player, StatsPeriod.WEEKLY).modes()).isEmpty();
    }

    @Test
    void addedXpGoesToEveryPeriodOfTheFamily() {
        UUID player = UUID.randomUUID();

        transactions.inTransaction("test.xp", () -> {
            repository.addXp(player, family, 4500, WEDNESDAY, SAO_PAULO);
            return null;
        });

        assertThat(stats(player, StatsPeriod.TOTAL).family(family).xp()).isEqualTo(4500);
        assertThat(stats(player, StatsPeriod.MONTHLY).family(family).xp()).isEqualTo(4500);
        assertThat(stats(player, StatsPeriod.TOTAL).family(family).games()).isZero();
    }

    @Test
    void storedXpAddsUpAndIsTakenAllAtOnce() {
        UUID player = UUID.randomUUID();

        transactions.inTransaction("test.store", () -> {
            repository.storeXp(player, 500, WEDNESDAY);
            repository.storeXp(player, 800, WEDNESDAY);
            return null;
        });

        assertThat(transactions.readOnly("test.stored", () -> repository.storedXp(player))).isEqualTo(1300);
        assertThat(transactions.inTransaction("test.take", () -> repository.takeStoredXp(player))).isEqualTo(1300);
        assertThat(transactions.inTransaction("test.take", () -> repository.takeStoredXp(player))).isZero();
        assertThat(transactions.readOnly("test.stored", () -> repository.storedXp(player))).isZero();
    }

    @Test
    void topsJoinTheAccountNameSkipZerosAndOrderByValue() {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        UUID nobody = UUID.randomUUID();
        transactions.inTransaction("test.account", () -> {
            new PostgresAccountRepository().save(Account.firstLogin(first, "Primeiro" + first.toString().substring(0, 4), true, WEDNESDAY));
            return null;
        });
        record(outcome(first, "a", DuelResult.WIN, 30), WEDNESDAY);
        record(outcome(first, "a", DuelResult.WIN, 30), WEDNESDAY);
        record(outcome(second, "a", DuelResult.WIN, 30), WEDNESDAY);
        record(outcome(nobody, "a", DuelResult.LOSS, 5), WEDNESDAY);

        List<TopEntry> top = transactions.readOnly("test.top",
            () -> repository.top(TopCategory.WINS, StatsScope.FAMILY, family, StatsPeriod.TOTAL, StatsPeriod.TOTAL_START, 10));

        assertThat(top).extracting(TopEntry::playerId).containsExactly(first, second);
        assertThat(top).extracting(TopEntry::position).containsExactly(1, 2);
        assertThat(top.getFirst().name()).startsWith("Primeiro");
        assertThat(top.get(1).name()).isEqualTo(second.toString());
        assertThat(top.getFirst().value()).isEqualTo(2);
    }

    @Test
    void theDailyWinstreakTopOfAModeOnlyCountsThatModeAndDay() {
        UUID today = UUID.randomUUID();
        UUID yesterday = UUID.randomUUID();
        UUID otherMode = UUID.randomUUID();
        record(outcome(today, "a", DuelResult.WIN, 30), WEDNESDAY);
        record(outcome(yesterday, "a", DuelResult.WIN, 30), WEDNESDAY.minus(Duration.ofDays(1)));
        record(outcome(otherMode, "b", DuelResult.WIN, 30), WEDNESDAY);

        List<TopEntry> top = transactions.readOnly("test.top",
            () -> repository.top(TopCategory.WINSTREAK, StatsScope.MODE, family + "a", StatsPeriod.DAILY, StatsPeriod.DAILY.start(WEDNESDAY, SAO_PAULO), 10));

        assertThat(top).extracting(TopEntry::playerId).containsExactly(today);
        assertThat(top.getFirst().value()).isEqualTo(1);
    }

    @Test
    void aMatchIsOnlyClaimedOnce() {
        UUID match = UUID.randomUUID();

        assertThat(transactions.inTransaction("test.claim", () -> repository.claimMatch(match, WEDNESDAY))).isTrue();
        assertThat(transactions.inTransaction("test.claim", () -> repository.claimMatch(match, WEDNESDAY))).isFalse();
    }

    private DuelStats stats(UUID player, StatsPeriod period) {
        return transactions.readOnly("test.stats", () -> repository.stats(player, period, period.start(WEDNESDAY, SAO_PAULO)));
    }

    private void record(DuelOutcome outcome, Instant at) {
        transactions.inTransaction("test.record", () -> {
            repository.record(outcome, at, SAO_PAULO);
            return null;
        });
    }

    private DuelOutcome outcome(UUID player, String mode, DuelResult result, long xp) {
        return new DuelOutcome(player, family + mode, family, 1, 1, 2, result, xp);
    }
}

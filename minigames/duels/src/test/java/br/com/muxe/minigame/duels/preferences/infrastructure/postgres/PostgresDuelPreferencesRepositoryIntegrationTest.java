package br.com.muxe.minigame.duels.preferences.infrastructure.postgres;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.common.concurrent.MainThreadGuard;
import br.com.muxe.core.common.metrics.simple.SimpleMetricRegistry;
import br.com.muxe.core.common.persistence.database.Database;
import br.com.muxe.core.common.persistence.database.DatabaseConfig;
import br.com.muxe.core.common.persistence.migration.MigrationRunner;
import br.com.muxe.core.common.persistence.transaction.JdbcTransactions;
import br.com.muxe.minigame.duels.kit.KitLayout;
import br.com.muxe.minigame.duels.preferences.domain.DuelPreferences;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Testcontainers(disabledWithoutDocker = true)
class PostgresDuelPreferencesRepositoryIntegrationTest {

    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18-alpine");

    private static final Instant NOW = Instant.parse("2026-11-04T15:00:00Z");

    private static Database database;
    private static JdbcTransactions transactions;

    private final PostgresDuelPreferencesRepository repository = new PostgresDuelPreferencesRepository();

    @BeforeAll
    static void migrate() {
        DatabaseConfig config = new DatabaseConfig(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword(), 2, Duration.ofSeconds(5), true);
        database = Database.connect(config, "duels-preferences-test", new SimpleMetricRegistry());
        ClassLoader classLoader = PostgresDuelPreferencesRepositoryIntegrationTest.class.getClassLoader();
        MigrationRunner migrations = new MigrationRunner(database.dataSource());
        migrations.migrate("core", classLoader);
        migrations.migrate("duels", classLoader);
        transactions = new JdbcTransactions(database.dataSource(), MainThreadGuard.none(), new SimpleMetricRegistry());
    }

    @AfterAll
    static void close() {
        database.close();
    }

    @Test
    void preferencesAreSavedAndReplaced() {
        UUID player = UUID.randomUUID();

        assertThat(transactions.readOnly("test.find", () -> repository.find(player))).isEmpty();
        save(player, new DuelPreferences("the_bridge", false, true, 100, true));
        save(player, new DuelPreferences("uhc", false, false, 150, false, List.of("uhc", "sumo")));

        assertThat(transactions.readOnly("test.find", () -> repository.find(player))).contains(new DuelPreferences("uhc", false, false, 150, false, List.of("uhc", "sumo")));
    }

    @Test
    void layoutsAreKeptPerKitAndCanBeRemoved() {
        UUID player = UUID.randomUUID();
        KitLayout layout = KitLayout.parse("36:37,37:36");

        transactions.inTransaction("test.layout", () -> {
            repository.saveLayout(player, "uhc", layout, NOW);
            repository.saveLayout(player, "combo", KitLayout.parse("36:36"), NOW);
            repository.saveLayout(player, "uhc", layout, NOW);
            return null;
        });
        assertThat(transactions.readOnly("test.layouts", () -> repository.layouts(player))).containsEntry("uhc", layout).hasSize(2);

        transactions.inTransaction("test.remove", () -> {
            repository.removeLayout(player, "combo");
            return null;
        });
        assertThat(transactions.readOnly("test.layouts", () -> repository.layouts(player))).containsOnlyKeys("uhc");
    }

    private void save(UUID player, DuelPreferences preferences) {
        transactions.inTransaction("test.save", () -> {
            repository.save(player, preferences, NOW);
            return null;
        });
    }
}

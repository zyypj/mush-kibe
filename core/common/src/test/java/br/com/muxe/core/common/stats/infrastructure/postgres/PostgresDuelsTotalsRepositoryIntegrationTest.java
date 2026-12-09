package br.com.muxe.core.common.stats.infrastructure.postgres;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.core.common.concurrent.MainThreadGuard;
import br.com.muxe.core.common.metrics.simple.SimpleMetricRegistry;
import br.com.muxe.core.common.persistence.database.Database;
import br.com.muxe.core.common.persistence.database.DatabaseConfig;
import br.com.muxe.core.common.persistence.transaction.JdbcTransactions;
import br.com.muxe.core.common.stats.domain.DuelsCounters;
import br.com.muxe.core.common.stats.domain.DuelsTotals;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Testcontainers(disabledWithoutDocker = true)
class PostgresDuelsTotalsRepositoryIntegrationTest {

    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18-alpine");

    private static Database database;
    private static JdbcTransactions transactions;

    private final PostgresDuelsTotalsRepository repository = new PostgresDuelsTotalsRepository();

    @BeforeAll
    static void createTheDuelsTable() throws SQLException {
        DatabaseConfig config = new DatabaseConfig(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword(), 2, Duration.ofSeconds(5), true);
        database = Database.connect(config, "core-test", new SimpleMetricRegistry());
        transactions = new JdbcTransactions(database.dataSource(), MainThreadGuard.none(), new SimpleMetricRegistry());
        try (Connection connection = database.dataSource().getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("CREATE SCHEMA duels");
            statement.execute("""
                CREATE TABLE duels.player_stats (
                    player_id UUID NOT NULL, scope VARCHAR(8) NOT NULL, target VARCHAR(32) NOT NULL, period VARCHAR(16) NOT NULL,
                    period_start DATE NOT NULL, games BIGINT NOT NULL DEFAULT 0, wins BIGINT NOT NULL DEFAULT 0, losses BIGINT NOT NULL DEFAULT 0,
                    kills BIGINT NOT NULL DEFAULT 0, deaths BIGINT NOT NULL DEFAULT 0, goals BIGINT NOT NULL DEFAULT 0, winstreak BIGINT NOT NULL DEFAULT 0,
                    best_winstreak BIGINT NOT NULL DEFAULT 0, xp BIGINT NOT NULL DEFAULT 0, updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                    PRIMARY KEY (player_id, scope, target, period, period_start))
                """);
            commit(connection);
        }
    }

    @AfterAll
    static void close() {
        database.close();
    }

    @Test
    void readsTheLifetimeCountersOfEveryFamilyAndModeAndIgnoresTheShorterPeriods() throws SQLException {
        UUID player = UUID.randomUUID();
        insert(player, "familia", "the_bridge", "total", PostgresDuelsTotalsRepository.TOTAL_START, 155, 129, 378, 17_132);
        insert(player, "modo", "the_bridge_2v2", "total", PostgresDuelsTotalsRepository.TOTAL_START, 57, 47, 117, 0);
        insert(player, "familia", "the_bridge", "semanal", LocalDate.of(2026, 12, 7), 3, 2, 1, 40);

        DuelsTotals totals = transactions.readOnly("test.totals", () -> repository.totals(player));

        assertThat(totals.family("the_bridge").games()).isEqualTo(155);
        assertThat(totals.family("the_bridge").objective()).isEqualTo(378);
        assertThat(totals.family("the_bridge").xp()).isEqualTo(17_132);
        assertThat(totals.mode("the_bridge_2v2").wins()).isEqualTo(47);
        assertThat(totals.family("sumo")).isEqualTo(DuelsCounters.ZERO);
        assertThat(totals.families()).containsOnlyKeys("the_bridge");
        assertThat(totals.modes()).containsOnlyKeys("the_bridge_2v2");
    }

    private static void insert(UUID player, String scope, String target, String period, LocalDate start, long games, long wins, long goals, long xp)
        throws SQLException {
        try (Connection connection = database.dataSource().getConnection();
             PreparedStatement insert = connection.prepareStatement(
                 "INSERT INTO duels.player_stats (player_id, scope, target, period, period_start, games, wins, goals, xp) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            insert.setObject(1, player);
            insert.setString(2, scope);
            insert.setString(3, target);
            insert.setString(4, period);
            insert.setObject(5, start);
            insert.setLong(6, games);
            insert.setLong(7, wins);
            insert.setLong(8, goals);
            insert.setLong(9, xp);
            insert.executeUpdate();
            commit(connection);
        }
    }

    private static void commit(Connection connection) throws SQLException {
        if (!connection.getAutoCommit()) {
            connection.commit();
        }
    }
}

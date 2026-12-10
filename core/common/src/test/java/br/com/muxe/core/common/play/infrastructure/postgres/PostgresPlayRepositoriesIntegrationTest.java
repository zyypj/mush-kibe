package br.com.muxe.core.common.play.infrastructure.postgres;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import br.com.muxe.core.common.concurrent.MainThreadGuard;
import br.com.muxe.core.common.metrics.simple.SimpleMetricRegistry;
import br.com.muxe.core.common.persistence.database.Database;
import br.com.muxe.core.common.persistence.database.DatabaseConfig;
import br.com.muxe.core.common.persistence.migration.MigrationRunner;
import br.com.muxe.core.common.persistence.transaction.JdbcTransactions;
import br.com.muxe.core.common.play.domain.PlayTopEntry;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Testcontainers(disabledWithoutDocker = true)
class PostgresPlayRepositoriesIntegrationTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 10);
    private static final UUID OLD_FAVOURITE = UUID.randomUUID();

    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18-alpine");

    private static Database database;
    private static JdbcTransactions transactions;

    private final PostgresFavouriteMapRepository favourites = new PostgresFavouriteMapRepository();
    private final PostgresPlayTopRepository tops = new PostgresPlayTopRepository();

    @BeforeAll
    static void migrate() throws SQLException {
        DatabaseConfig config = new DatabaseConfig(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword(), 2, Duration.ofSeconds(5), true);
        database = Database.connect(config, "core-test", new SimpleMetricRegistry());
        try (Connection connection = database.dataSource().getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("CREATE SCHEMA bedwars");
            statement.execute("CREATE TABLE bedwars.favourite_maps (player_id UUID NOT NULL, arena VARCHAR(64) NOT NULL, created_at TIMESTAMPTZ NOT NULL, "
                + "PRIMARY KEY (player_id, arena))");
            statement.execute("INSERT INTO bedwars.favourite_maps VALUES ('" + OLD_FAVOURITE + "', 'farol', now())");
            statement.execute("""
                CREATE TABLE bedwars.player_stats (player_id UUID NOT NULL, mode VARCHAR(16) NOT NULL, period VARCHAR(16) NOT NULL, period_start DATE NOT NULL,
                    winstreak BIGINT NOT NULL DEFAULT 0, PRIMARY KEY (player_id, mode, period, period_start))
                """);
            statement.execute("CREATE SCHEMA duels");
            statement.execute("""
                CREATE TABLE duels.player_stats (player_id UUID NOT NULL, scope VARCHAR(8) NOT NULL, target VARCHAR(32) NOT NULL, period VARCHAR(16) NOT NULL,
                    period_start DATE NOT NULL, winstreak BIGINT NOT NULL DEFAULT 0, PRIMARY KEY (player_id, scope, target, period, period_start))
                """);
            commit(connection);
        }
        new MigrationRunner(database.dataSource()).migrate("core", PostgresPlayRepositoriesIntegrationTest.class.getClassLoader());
        transactions = new JdbcTransactions(database.dataSource(), MainThreadGuard.none(), new SimpleMetricRegistry());
    }

    @AfterAll
    static void close() {
        database.close();
    }

    @Test
    void theOldBedWarsFavouritesAreKeptAndEachGameTogglesItsOwn() {
        UUID player = UUID.randomUUID();
        Instant at = Instant.parse("2026-12-10T03:00:00Z");

        assertThat(transactions.readOnly("test.old", () -> favourites.favourites(OLD_FAVOURITE, "bedwars"))).containsExactly("farol");
        assertThat(transactions.inTransaction("test.add", () -> favourites.toggle(player, "duels", "casa_na_arvore", at))).isTrue();
        assertThat(transactions.inTransaction("test.add", () -> favourites.toggle(player, "bedwars", "aurora", at))).isTrue();
        assertThat(transactions.readOnly("test.duels", () -> favourites.favourites(player, "duels"))).containsExactly("casa_na_arvore");
        assertThat(transactions.inTransaction("test.remove", () -> favourites.toggle(player, "duels", "casa_na_arvore", at))).isFalse();
        assertThat(transactions.readOnly("test.duels", () -> favourites.favourites(player, "duels"))).isEmpty();
        assertThat(transactions.readOnly("test.bedwars", () -> favourites.favourites(player, "bedwars"))).containsExactly("aurora");
    }

    @Test
    void theDailyWinstreakTopOfEachGameSkipsZeroesAndOtherDays() throws SQLException {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        execute("INSERT INTO bedwars.player_stats VALUES (?, 'solo', 'diario', ?, 7)", first, TODAY);
        execute("INSERT INTO bedwars.player_stats VALUES (?, 'solo', 'diario', ?, 3)", second, TODAY);
        execute("INSERT INTO bedwars.player_stats VALUES (?, 'solo', 'diario', ?, 9)", UUID.randomUUID(), TODAY.minusDays(1));
        execute("INSERT INTO bedwars.player_stats VALUES (?, 'solo', 'diario', ?, 0)", UUID.randomUUID(), TODAY);
        execute("INSERT INTO duels.player_stats VALUES (?, 'modo', 'the_bridge_2v2', 'diario', ?, 4)", first, TODAY);
        execute("INSERT INTO duels.player_stats VALUES (?, 'familia', 'the_bridge', 'diario', ?, 6)", second, TODAY);

        assertThat(transactions.readOnly("test.bedwars", () -> tops.dailyWinstreak("bedwars", "solo", TODAY, 3)))
            .extracting(PlayTopEntry::playerId, PlayTopEntry::value)
            .containsExactly(tuple(first, 7L), tuple(second, 3L));
        assertThat(transactions.readOnly("test.mode", () -> tops.dailyWinstreak("duels", "modo:the_bridge_2v2", TODAY, 3)))
            .extracting(PlayTopEntry::playerId).containsExactly(first);
        assertThat(transactions.readOnly("test.family", () -> tops.dailyWinstreak("duels", "the_bridge", TODAY, 3)))
            .extracting(PlayTopEntry::playerId).containsExactly(second);
        assertThat(transactions.readOnly("test.name", () -> tops.dailyWinstreak("duels", "the_bridge", TODAY, 3)).getFirst().name()).isEqualTo(second.toString());
        assertThat(transactions.readOnly("test.unknown", () -> tops.dailyWinstreak("skywars", "solo", TODAY, 3))).isEmpty();
    }

    private static void execute(String sql, UUID player, LocalDate day) throws SQLException {
        try (Connection connection = database.dataSource().getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, player);
            statement.setObject(2, day);
            statement.executeUpdate();
            commit(connection);
        }
    }

    private static void commit(Connection connection) throws SQLException {
        if (!connection.getAutoCommit()) {
            connection.commit();
        }
    }
}

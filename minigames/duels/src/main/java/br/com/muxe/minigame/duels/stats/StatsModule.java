package br.com.muxe.minigame.duels.stats;

import br.com.muxe.core.common.cqrs.command.CommandBus;
import br.com.muxe.core.common.cqrs.query.QueryBus;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.minigame.duels.stats.application.command.AddFamilyXpCommand;
import br.com.muxe.minigame.duels.stats.application.command.AddFamilyXpHandler;
import br.com.muxe.minigame.duels.stats.application.command.RecordDuelCommand;
import br.com.muxe.minigame.duels.stats.application.command.RecordDuelHandler;
import br.com.muxe.minigame.duels.stats.application.command.RedeemStoredXpCommand;
import br.com.muxe.minigame.duels.stats.application.command.RedeemStoredXpHandler;
import br.com.muxe.minigame.duels.stats.application.command.StoreXpCommand;
import br.com.muxe.minigame.duels.stats.application.command.StoreXpHandler;
import br.com.muxe.minigame.duels.stats.application.query.FindDuelStatsHandler;
import br.com.muxe.minigame.duels.stats.application.query.FindDuelStatsQuery;
import br.com.muxe.minigame.duels.stats.application.query.FindDuelTopHandler;
import br.com.muxe.minigame.duels.stats.application.query.FindDuelTopQuery;
import br.com.muxe.minigame.duels.stats.domain.DuelsStatsRepository;
import br.com.muxe.minigame.duels.stats.infrastructure.postgres.PostgresDuelsStatsRepository;
import java.time.Clock;
import java.time.ZoneId;

public final class StatsModule {

    private StatsModule() {
    }

    public static void register(CommandBus commands, QueryBus queries, Transactions transactions, Clock clock, ZoneId zone) {
        register(commands, queries, new PostgresDuelsStatsRepository(), transactions, clock, zone);
    }

    public static void register(CommandBus commands, QueryBus queries, DuelsStatsRepository stats, Transactions transactions, Clock clock, ZoneId zone) {
        commands.register(RecordDuelCommand.class, new RecordDuelHandler(stats, transactions, clock, zone));
        commands.register(AddFamilyXpCommand.class, new AddFamilyXpHandler(stats, transactions, clock, zone));
        commands.register(StoreXpCommand.class, new StoreXpHandler(stats, transactions, clock));
        commands.register(RedeemStoredXpCommand.class, new RedeemStoredXpHandler(stats, transactions, clock, zone));
        queries.register(FindDuelStatsQuery.class, new FindDuelStatsHandler(stats, transactions, clock, zone));
        queries.register(FindDuelTopQuery.class, new FindDuelTopHandler(stats, transactions, clock, zone));
    }
}

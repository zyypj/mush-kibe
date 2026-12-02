package br.com.muxe.core.common.playtime;

import br.com.muxe.core.common.cqrs.command.CommandBus;
import br.com.muxe.core.common.cqrs.query.QueryBus;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.core.common.playtime.application.command.AddPlaytimeCommand;
import br.com.muxe.core.common.playtime.application.command.AddPlaytimeHandler;
import br.com.muxe.core.common.playtime.application.query.FindPlaytimeHandler;
import br.com.muxe.core.common.playtime.application.query.FindPlaytimeQuery;
import br.com.muxe.core.common.playtime.domain.PlaytimeRepository;
import java.time.Clock;

public final class PlaytimeModule {

    private PlaytimeModule() {
    }

    public static void register(CommandBus commands, QueryBus queries, PlaytimeRepository playtime, Transactions transactions, Clock clock) {
        commands.register(AddPlaytimeCommand.class, new AddPlaytimeHandler(playtime, transactions, clock));
        queries.register(FindPlaytimeQuery.class, new FindPlaytimeHandler(playtime, transactions));
    }
}

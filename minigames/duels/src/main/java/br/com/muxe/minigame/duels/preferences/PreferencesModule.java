package br.com.muxe.minigame.duels.preferences;

import br.com.muxe.core.common.cqrs.command.CommandBus;
import br.com.muxe.core.common.cqrs.query.QueryBus;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.minigame.duels.preferences.application.command.SaveKitLayoutCommand;
import br.com.muxe.minigame.duels.preferences.application.command.SaveKitLayoutHandler;
import br.com.muxe.minigame.duels.preferences.application.command.SavePreferencesCommand;
import br.com.muxe.minigame.duels.preferences.application.command.SavePreferencesHandler;
import br.com.muxe.minigame.duels.preferences.application.query.FindPreferencesHandler;
import br.com.muxe.minigame.duels.preferences.application.query.FindPreferencesQuery;
import br.com.muxe.minigame.duels.preferences.domain.DuelPreferencesRepository;
import br.com.muxe.minigame.duels.preferences.infrastructure.postgres.PostgresDuelPreferencesRepository;
import java.time.Clock;

public final class PreferencesModule {

    private PreferencesModule() {
    }

    public static void register(CommandBus commands, QueryBus queries, Transactions transactions, Clock clock) {
        register(commands, queries, new PostgresDuelPreferencesRepository(), transactions, clock);
    }

    public static void register(CommandBus commands, QueryBus queries, DuelPreferencesRepository preferences, Transactions transactions, Clock clock) {
        commands.register(SavePreferencesCommand.class, new SavePreferencesHandler(preferences, transactions, clock));
        commands.register(SaveKitLayoutCommand.class, new SaveKitLayoutHandler(preferences, transactions, clock));
        queries.register(FindPreferencesQuery.class, new FindPreferencesHandler(preferences, transactions));
    }
}

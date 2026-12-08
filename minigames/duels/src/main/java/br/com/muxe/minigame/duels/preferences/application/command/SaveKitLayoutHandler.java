package br.com.muxe.minigame.duels.preferences.application.command;

import br.com.muxe.core.common.cqrs.command.CommandHandler;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.core.common.result.Result;
import br.com.muxe.minigame.duels.preferences.domain.DuelPreferencesRepository;
import java.time.Clock;

public final class SaveKitLayoutHandler implements CommandHandler<SaveKitLayoutCommand, Result<Void>> {

    private final DuelPreferencesRepository preferences;
    private final Transactions transactions;
    private final Clock clock;

    public SaveKitLayoutHandler(DuelPreferencesRepository preferences, Transactions transactions, Clock clock) {
        this.preferences = preferences;
        this.transactions = transactions;
        this.clock = clock;
    }

    @Override
    public Result<Void> handle(SaveKitLayoutCommand command) {
        return transactions.inTransaction("duels.kit_layouts.save", () -> {
            if (command.layout().isDefault()) {
                preferences.removeLayout(command.playerId(), command.kit());
            } else {
                preferences.saveLayout(command.playerId(), command.kit(), command.layout(), clock.instant());
            }
            return Result.success();
        });
    }
}

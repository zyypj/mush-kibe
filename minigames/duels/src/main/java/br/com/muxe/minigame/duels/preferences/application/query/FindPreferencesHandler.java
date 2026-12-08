package br.com.muxe.minigame.duels.preferences.application.query;

import br.com.muxe.core.common.cqrs.query.QueryHandler;
import br.com.muxe.core.common.persistence.transaction.Transactions;
import br.com.muxe.minigame.duels.preferences.application.query.FindPreferencesQuery.Found;
import br.com.muxe.minigame.duels.preferences.domain.DuelPreferences;
import br.com.muxe.minigame.duels.preferences.domain.DuelPreferencesRepository;

public final class FindPreferencesHandler implements QueryHandler<FindPreferencesQuery, Found> {

    private final DuelPreferencesRepository preferences;
    private final Transactions transactions;

    public FindPreferencesHandler(DuelPreferencesRepository preferences, Transactions transactions) {
        this.preferences = preferences;
        this.transactions = transactions;
    }

    @Override
    public Found handle(FindPreferencesQuery query) {
        return transactions.readOnly("duels.preferences.find", () -> new Found(
            preferences.find(query.playerId()).orElse(DuelPreferences.DEFAULTS),
            preferences.layouts(query.playerId())
        ));
    }
}

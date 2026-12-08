package br.com.muxe.minigame.duels.stats.application.command;

import br.com.muxe.core.common.cqrs.command.Command;
import br.com.muxe.core.common.result.Result;
import br.com.muxe.minigame.duels.stats.domain.DuelOutcome;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public record RecordDuelCommand(UUID matchId, List<DuelOutcome> outcomes) implements Command<Result<Void>> {

    public RecordDuelCommand {
        Objects.requireNonNull(matchId, "matchId");
        outcomes = List.copyOf(Objects.requireNonNull(outcomes, "outcomes"));
        Set<UUID> players = new HashSet<>();
        for (DuelOutcome outcome : outcomes) {
            if (!players.add(outcome.playerId())) {
                throw new IllegalArgumentException("The player " + outcome.playerId() + " has more than one outcome in the duel");
            }
        }
    }
}

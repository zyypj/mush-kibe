package br.com.muxe.minigame.duels.stats.application.command;

import br.com.muxe.core.common.cqrs.command.Command;
import br.com.muxe.core.common.result.Result;
import java.util.Objects;
import java.util.UUID;

public record AddFamilyXpCommand(UUID playerId, String family, long xp) implements Command<Result<Void>> {

    public AddFamilyXpCommand {
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(family, "family");
        if (xp <= 0) {
            throw new IllegalArgumentException("The added XP must be positive");
        }
    }
}

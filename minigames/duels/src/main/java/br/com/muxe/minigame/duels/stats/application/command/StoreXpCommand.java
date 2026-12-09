package br.com.muxe.minigame.duels.stats.application.command;

import br.com.muxe.core.common.cqrs.command.Command;
import br.com.muxe.core.common.result.Result;
import java.util.Objects;
import java.util.UUID;

public record StoreXpCommand(UUID playerId, long xp) implements Command<Result<Void>> {

    public StoreXpCommand {
        Objects.requireNonNull(playerId, "playerId");
        if (xp <= 0) {
            throw new IllegalArgumentException("The stored XP must be positive");
        }
    }
}

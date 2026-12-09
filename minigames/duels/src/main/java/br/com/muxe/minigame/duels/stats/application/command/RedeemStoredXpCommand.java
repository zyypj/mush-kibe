package br.com.muxe.minigame.duels.stats.application.command;

import br.com.muxe.core.common.cqrs.command.Command;
import br.com.muxe.core.common.result.Result;
import java.util.Objects;
import java.util.UUID;

public record RedeemStoredXpCommand(UUID playerId, String family) implements Command<Result<Long>> {

    public static final String NOTHING_STORED = "duels.stored-xp.empty";

    public RedeemStoredXpCommand {
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(family, "family");
    }
}

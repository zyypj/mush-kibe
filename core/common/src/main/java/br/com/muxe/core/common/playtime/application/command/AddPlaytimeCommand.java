package br.com.muxe.core.common.playtime.application.command;

import br.com.muxe.core.common.cqrs.command.Command;
import br.com.muxe.core.common.result.Result;
import java.time.Duration;
import java.util.Objects;
import java.util.UUID;

public record AddPlaytimeCommand(UUID playerId, Duration played) implements Command<Result<Void>> {

    public AddPlaytimeCommand {
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(played, "played");
    }
}

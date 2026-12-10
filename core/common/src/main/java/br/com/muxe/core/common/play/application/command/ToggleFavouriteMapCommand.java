package br.com.muxe.core.common.play.application.command;

import br.com.muxe.core.common.cqrs.command.Command;
import br.com.muxe.core.common.result.Result;
import java.util.Objects;
import java.util.UUID;

public record ToggleFavouriteMapCommand(UUID playerId, String game, String arena) implements Command<Result<Boolean>> {

    public static final int MAX_LENGTH = 64;

    public ToggleFavouriteMapCommand {
        Objects.requireNonNull(playerId, "playerId");
        if (game == null || game.isBlank() || game.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Invalid game: " + game);
        }
        if (arena == null || arena.isBlank() || arena.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Invalid arena: " + arena);
        }
    }
}

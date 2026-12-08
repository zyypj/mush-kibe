package br.com.muxe.minigame.duels.preferences.application.command;

import br.com.muxe.core.common.cqrs.command.Command;
import br.com.muxe.core.common.result.Result;
import br.com.muxe.minigame.duels.kit.KitLayout;
import java.util.Objects;
import java.util.UUID;

public record SaveKitLayoutCommand(UUID playerId, String kit, KitLayout layout) implements Command<Result<Void>> {

    public SaveKitLayoutCommand {
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(kit, "kit");
        Objects.requireNonNull(layout, "layout");
    }
}

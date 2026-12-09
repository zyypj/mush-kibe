package br.com.muxe.core.bukkit.spectate;

import br.com.muxe.core.bukkit.command.framework.annotation.Arg;
import br.com.muxe.core.bukkit.command.framework.annotation.Command;
import br.com.muxe.core.bukkit.command.framework.annotation.Suggest;
import br.com.muxe.core.bukkit.command.framework.completion.SuggestionRegistry;
import org.bukkit.entity.Player;

public final class SpectateCommand {

    private final SpectateService service;

    public SpectateCommand(SpectateService service) {
        this.service = service;
    }

    @Command(name = "assistir", aliases = "spec", description = "Watches the match of a player anywhere on the network.")
    public void spectate(Player player, @Arg("jogador") @Suggest(provider = SuggestionRegistry.PLAYERS) String target) {
        service.spectate(player, target);
    }
}

package br.com.muxe.minigame.duels.command;

import br.com.muxe.core.bukkit.command.framework.annotation.Arg;
import br.com.muxe.core.bukkit.command.framework.annotation.Command;
import br.com.muxe.core.bukkit.command.framework.annotation.Default;
import br.com.muxe.core.bukkit.command.framework.annotation.Subcommand;
import br.com.muxe.core.bukkit.command.framework.annotation.Suggest;
import br.com.muxe.core.bukkit.command.framework.completion.SuggestionRegistry;
import br.com.muxe.minigame.duels.lobby.challenge.DuelChallenger;
import org.bukkit.entity.Player;

@Command(name = "duel", aliases = "duelo", description = "Challenges a player to a private duel.")
public final class DuelCommand {

    private final DuelChallenger challenger;

    public DuelCommand(DuelChallenger challenger) {
        this.challenger = challenger;
    }

    @Default
    public void challenge(Player player, @Arg("jogador") @Suggest(provider = SuggestionRegistry.PLAYERS) String target) {
        challenger.challenge(player, target);
    }

    @Subcommand("aceitar")
    public void accept(Player player, @Arg("jogador") @Suggest(provider = SuggestionRegistry.PLAYERS) String challengerName) {
        challenger.accept(player, challengerName);
    }
}

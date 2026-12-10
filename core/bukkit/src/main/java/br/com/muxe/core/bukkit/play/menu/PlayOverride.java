package br.com.muxe.core.bukkit.play.menu;

import java.util.Optional;
import org.bukkit.entity.Player;

@FunctionalInterface
public interface PlayOverride {

    void play(Player player, String mode, Optional<String> arena);
}

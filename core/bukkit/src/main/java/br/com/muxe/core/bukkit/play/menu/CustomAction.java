package br.com.muxe.core.bukkit.play.menu;

import java.util.function.Consumer;
import org.bukkit.entity.Player;

@FunctionalInterface
public interface CustomAction {

    void run(Player player, String value, Back back);

    record Back(String title, Consumer<Player> open) {
    }
}

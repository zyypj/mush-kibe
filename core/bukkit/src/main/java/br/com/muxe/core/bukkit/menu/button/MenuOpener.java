package br.com.muxe.core.bukkit.menu.button;

import org.bukkit.entity.Player;

@FunctionalInterface
public interface MenuOpener {

    MenuOpener NONE = (player, game, menu) -> false;

    boolean open(Player player, String game, String menu);
}

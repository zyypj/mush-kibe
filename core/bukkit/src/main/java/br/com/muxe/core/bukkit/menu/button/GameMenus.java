package br.com.muxe.core.bukkit.menu.button;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiPredicate;
import org.bukkit.entity.Player;

public final class GameMenus {

    private final Map<String, BiPredicate<Player, String>> openers = new ConcurrentHashMap<>();

    public void provide(String game, BiPredicate<Player, String> opener) {
        openers.put(game.toLowerCase(Locale.ROOT), opener);
    }

    public void clear(String game) {
        openers.remove(game.toLowerCase(Locale.ROOT));
    }

    public boolean open(Player player, String game, String menu) {
        if (menu.isBlank()) {
            return false;
        }
        BiPredicate<Player, String> opener = openers.get(game.toLowerCase(Locale.ROOT));
        return opener != null && opener.test(player, menu);
    }
}

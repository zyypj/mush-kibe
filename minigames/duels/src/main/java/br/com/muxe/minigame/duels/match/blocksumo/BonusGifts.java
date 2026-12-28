package br.com.muxe.minigame.duels.match.blocksumo;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.core.common.language.domain.Localized;
import br.com.muxe.minigame.api.runtime.MatchRuntime;
import br.com.muxe.minigame.duels.game.blocksumo.ItemClock;
import br.com.muxe.minigame.duels.kit.ArenaItems;
import br.com.muxe.minigame.duels.match.DuelMatch;
import br.com.muxe.minigame.duels.settings.DuelSounds;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.entity.Player;

final class BonusGifts {

    private final MatchRuntime<DuelMatch> runtime;
    private final ItemClock clock;
    private final Localized<ArenaItems> items;
    private final DuelSounds sounds;

    BonusGifts(MatchRuntime<DuelMatch> runtime, int seconds, Localized<ArenaItems> items, DuelSounds sounds) {
        this.runtime = runtime;
        this.clock = new ItemClock(items.standard().bonus().isEmpty() ? 0 : seconds);
        this.items = items;
        this.sounds = sounds;
    }

    int left(int elapsed) {
        return clock.left(elapsed);
    }

    void second(int elapsed) {
        if (!clock.due(elapsed)) {
            return;
        }
        for (Player player : runtime.onlinePlayers()) {
            if (runtime.match().isAlive(player.getUniqueId())) {
                give(player);
            }
        }
    }

    private void give(Player player) {
        UUID id = player.getUniqueId();
        List<ItemBuilder> pool = items.in(runtime.language(id)).bonus();
        ItemBuilder item = pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
        player.getInventory().addItem(item.build());
        player.sendMessage(runtime.message(id, "bonus-item", "item", item.name()));
        DuelSounds.play(sounds.bonusItem(), player);
    }
}

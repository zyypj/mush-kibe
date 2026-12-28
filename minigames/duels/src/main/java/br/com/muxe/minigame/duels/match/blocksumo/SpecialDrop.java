package br.com.muxe.minigame.duels.match.blocksumo;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.core.common.language.domain.Localized;
import br.com.muxe.core.common.language.domain.Text;
import br.com.muxe.minigame.api.runtime.MatchRuntime;
import br.com.muxe.minigame.duels.game.blocksumo.ItemClock;
import br.com.muxe.minigame.duels.game.blocksumo.ParticleRing;
import br.com.muxe.minigame.duels.kit.ArenaItems;
import br.com.muxe.minigame.duels.match.DuelMatch;
import br.com.muxe.minigame.duels.settings.DuelSounds;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.util.Vector;

final class SpecialDrop {

    private static final int LAST_SECONDS = 5;
    private static final double DROP_HEIGHT = 1.5;
    private static final double RING_HEIGHT = 1.1;
    private static final float FIZZ_STEP = 0.1f;
    private static final int VIEW_RADIUS = 64;

    private final MatchRuntime<DuelMatch> runtime;
    private final Block gold;
    private final ItemClock clock;
    private final Localized<ArenaItems> items;
    private final DuelSounds sounds;
    private final ParticleRing ring = new ParticleRing(0.6);
    private final Map<UUID, Integer> dropped = new HashMap<>();
    private boolean arriving;
    private int ticks;

    SpecialDrop(MatchRuntime<DuelMatch> runtime, Block gold, int seconds, Localized<ArenaItems> items, DuelSounds sounds) {
        this.runtime = runtime;
        this.gold = gold;
        this.clock = new ItemClock(items.standard().special().isEmpty() ? 0 : seconds);
        this.items = items;
        this.sounds = sounds;
    }

    void second(int elapsed) {
        if (!clock.enabled()) {
            return;
        }
        if (clock.due(elapsed)) {
            arriving = false;
            drop();
            return;
        }
        int left = clock.untilDue(elapsed);
        arriving = left <= LAST_SECONDS;
        if (clock.warns(elapsed)) {
            runtime.announce(left == 1 ? "special-item-soon-one" : "special-item-soon", "seconds", String.valueOf(left));
        }
        if (arriving) {
            gold.getWorld().playSound(above(RING_HEIGHT), Sound.FIZZ, 1f, 1 + left * FIZZ_STEP);
        }
    }

    void tick() {
        if (!arriving) {
            return;
        }
        ticks++;
        Location point = above(RING_HEIGHT).add(ring.x(ticks), 0, ring.z(ticks));
        for (Player viewer : runtime.onlinePlayers()) {
            viewer.spigot().playEffect(point, Effect.FLAME, 0, 0, 0, 0, 0, 0, 1, VIEW_RADIUS);
        }
    }

    void pickup(Player player, PlayerPickupItemEvent event) {
        Integer index = dropped.remove(event.getItem().getUniqueId());
        if (index == null) {
            return;
        }
        event.setCancelled(true);
        event.getItem().remove();
        player.getInventory().addItem(items.in(runtime.language(player.getUniqueId())).special().get(index).build());
        player.playSound(player.getLocation(), Sound.ITEM_PICKUP, 0.2f, 2f);
    }

    private void drop() {
        int index = ThreadLocalRandom.current().nextInt(items.standard().special().size());
        ItemBuilder special = items.standard().special().get(index);
        Item entity = gold.getWorld().dropItem(above(DROP_HEIGHT), special.build());
        entity.setVelocity(new Vector());
        entity.setPickupDelay(0);
        dropped.put(entity.getUniqueId(), index);
        Text name = language -> items.in(language).special().get(index).name();
        runtime.announceLines("special-item-spawned", "item", name);
        runtime.onlinePlayers().forEach(player -> DuelSounds.play(sounds.specialItem(), player));
    }

    private Location above(double height) {
        return gold.getLocation().add(0.5, height, 0.5);
    }
}

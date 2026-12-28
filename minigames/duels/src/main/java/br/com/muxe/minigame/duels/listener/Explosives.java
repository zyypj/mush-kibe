package br.com.muxe.minigame.duels.listener;

import br.com.muxe.core.bukkit.nms.Fireballs;
import br.com.muxe.core.bukkit.nms.PrimedTnt;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Player;

final class Explosives {

    private static final float FIREBALL_YIELD = 2.0f;
    private static final double FIREBALL_ACCELERATION = 0.1;
    private static final float TNT_YIELD = 3.0f;
    private static final int TNT_FUSE_TICKS = 60;

    private final Map<UUID, UUID> owners = new ConcurrentHashMap<>();

    void launch(Player player) {
        Fireball fireball = player.launchProjectile(Fireball.class);
        Fireballs.accelerate(fireball, player.getLocation().getDirection(), FIREBALL_ACCELERATION);
        fireball.setIsIncendiary(false);
        fireball.setYield(FIREBALL_YIELD);
        owners.put(fireball.getUniqueId(), player.getUniqueId());
    }

    void prime(Player player, Block block) {
        owners.put(PrimedTnt.spawn(block.getLocation().add(0.5, 0, 0.5), player, TNT_FUSE_TICKS, TNT_YIELD).getUniqueId(), player.getUniqueId());
    }

    Optional<UUID> owner(Entity explosive) {
        return Optional.ofNullable(owners.get(explosive.getUniqueId()));
    }
}

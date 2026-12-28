package br.com.muxe.core.bukkit.effect;

import java.util.Collection;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class ColoredDust {

    private static final int VIEW_RADIUS = 64;

    private ColoredDust() {
    }

    public static void show(Collection<? extends Player> viewers, Location point, ParticleColor color) {
        for (Player viewer : viewers) {
            if (viewer.getWorld().equals(point.getWorld())) {
                viewer.spigot().playEffect(point, Effect.COLOURED_DUST, 0, 0,
                    color.redChannel(), color.greenChannel(), color.blueChannel(), 1f, 0, VIEW_RADIUS);
            }
        }
    }
}

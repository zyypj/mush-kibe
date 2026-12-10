package br.com.muxe.core.bukkit.nms;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class PlayerAbsorption {

    private final ServerInternals internals;
    private final Method hearts;

    private PlayerAbsorption(ServerInternals internals, Method hearts) {
        this.internals = internals;
        this.hearts = hearts;
    }

    public static Optional<PlayerAbsorption> resolve() {
        return ServerInternals.resolve("Absorption hearts").flatMap(internals -> {
            try {
                return Optional.of(new PlayerAbsorption(internals, internals.nms("EntityHuman").getMethod("getAbsorptionHearts")));
            } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
                Bukkit.getLogger().log(Level.WARNING, "[Muxe] Absorption hearts are unavailable on this server: " + exception);
                return Optional.empty();
            }
        });
    }

    public double of(Player player) {
        try {
            return ((Number) hearts.invoke(internals.player(player))).doubleValue();
        } catch (ReflectiveOperationException | RuntimeException exception) {
            return 0;
        }
    }
}

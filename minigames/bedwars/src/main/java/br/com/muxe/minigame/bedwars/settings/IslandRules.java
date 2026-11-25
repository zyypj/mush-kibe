package br.com.muxe.minigame.bedwars.settings;

import br.com.muxe.minigame.bedwars.game.IslandArea;
import org.bukkit.configuration.ConfigurationSection;

public record IslandRules(int scanRadius, int maxBlocks, int startDepth, IslandArea.Bounds bounds, HealPool healPool) {

    public static final IslandRules DEFAULTS = new IslandRules(40, 400_000, 8, new IslandArea.Bounds(2, 12, 6), new HealPool(100, 25, 2, 4.5, 64));

    public static IslandRules from(ConfigurationSection section) {
        if (section == null) {
            return DEFAULTS;
        }
        IslandArea.Bounds bounds = DEFAULTS.bounds();
        return new IslandRules(
            section.getInt("scan-radius", DEFAULTS.scanRadius()),
            section.getInt("max-blocks", DEFAULTS.maxBlocks()),
            section.getInt("start-depth", DEFAULTS.startDepth()),
            new IslandArea.Bounds(section.getInt("margin", bounds.margin()), section.getInt("above", bounds.above()), section.getInt("below", bounds.below())),
            HealPool.from(section.getConfigurationSection("heal-pool"))
        );
    }

    public record HealPool(int regenTicks, int particles, int particleEverySeconds, double particleHeight, int particleRange) {

        static HealPool from(ConfigurationSection section) {
            HealPool defaults = DEFAULTS.healPool();
            if (section == null) {
                return defaults;
            }
            return new HealPool(
                section.getInt("regen-seconds", defaults.regenTicks() / 20) * 20,
                section.getInt("particles", defaults.particles()),
                Math.max(1, section.getInt("particle-every-seconds", defaults.particleEverySeconds())),
                section.getDouble("particle-height", defaults.particleHeight()),
                section.getInt("particle-range", defaults.particleRange())
            );
        }
    }
}

package br.com.muxe.minigame.duels.mode;

import org.bukkit.configuration.ConfigurationSection;

public record BlockArenaRules(boolean enabled, int fadeTicks, int recolorTicks, int zoneTicks, int goldSeconds, int bonusSeconds, int specialSeconds) {

    public static final BlockArenaRules NONE = new BlockArenaRules(false, 0, 0, 0, 0, 0, 0);

    public static BlockArenaRules from(ConfigurationSection section) {
        if (section == null) {
            return NONE;
        }
        return new BlockArenaRules(
            true,
            section.getInt("fade-ticks", 100),
            section.getInt("recolor-ticks", 10),
            section.getInt("zone-ticks", 200),
            section.getInt("gold-seconds", 30),
            section.getInt("bonus-item-seconds", 30),
            section.getInt("special-item-seconds", 60)
        );
    }
}

package br.com.muxe.minigame.duels.settings;

import org.bukkit.configuration.ConfigurationSection;

public record DuelSettings(XpRewards xp, DuelSounds sounds, SkyWarsLoot loot) {

    public static DuelSettings from(ConfigurationSection root) {
        return new DuelSettings(
            XpRewards.from(root.getConfigurationSection("xp-rewards")),
            DuelSounds.from(root.getConfigurationSection("sounds")),
            SkyWarsLoot.from(root.getConfigurationSection("sky-wars-loot"))
        );
    }
}

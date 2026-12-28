package br.com.muxe.minigame.duels.settings;

import org.bukkit.configuration.ConfigurationSection;

public record Objectives(String bridge, String boxing, String lives, String bedAlive, String bedBroken, String fighter, String goalDots,
                         String lifeHearts, String pointsLeft, String livesLeft) {

    public static Objectives from(ConfigurationSection section) {
        if (section == null) {
            return new Objectives("", "", "", "", "", "{player}: &7{ping}ms", "", "", "", "");
        }
        return new Objectives(
            section.getString("bridge", ""),
            section.getString("boxing", ""),
            section.getString("lives", ""),
            section.getString("beds-alive", ""),
            section.getString("beds-broken", ""),
            section.getString("fighter", "{player}: &7{ping}ms"),
            section.getString("goal-dots", ""),
            section.getString("life-hearts", ""),
            section.getString("points-left", ""),
            section.getString("lives-left", "")
        );
    }
}

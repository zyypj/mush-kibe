package br.com.muxe.minigame.duels.settings;

import org.bukkit.configuration.ConfigurationSection;

public record Objectives(String bridge, String boxing, String lives, String bedAlive, String bedBroken) {

    public static Objectives from(ConfigurationSection section) {
        if (section == null) {
            return new Objectives("", "", "", "", "");
        }
        return new Objectives(
            section.getString("bridge", ""),
            section.getString("boxing", ""),
            section.getString("lives", ""),
            section.getString("beds-alive", ""),
            section.getString("beds-broken", "")
        );
    }
}

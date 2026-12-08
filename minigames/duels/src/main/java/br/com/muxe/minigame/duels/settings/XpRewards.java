package br.com.muxe.minigame.duels.settings;

import org.bukkit.configuration.ConfigurationSection;

public record XpRewards(int gamePlayed, int gameWin, int kill, int goal, int bedDestroyed) {

    public static final XpRewards NONE = new XpRewards(0, 0, 0, 0, 0);

    public static XpRewards from(ConfigurationSection section) {
        if (section == null) {
            return NONE;
        }
        return new XpRewards(
            section.getInt("game-played", 0),
            section.getInt("game-win", 0),
            section.getInt("kill", 0),
            section.getInt("goal", 0),
            section.getInt("bed-destroyed", 0)
        );
    }

    public long of(boolean won, long kills, long goals, long beds) {
        return gamePlayed + (won ? gameWin : 0) + kills * kill + goals * goal + beds * bedDestroyed;
    }
}

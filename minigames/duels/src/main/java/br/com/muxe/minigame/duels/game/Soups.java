package br.com.muxe.minigame.duels.game;

public final class Soups {

    public static final double HEAL = 7;

    private Soups() {
    }

    public static boolean worthDrinking(double health, double maxHealth) {
        return health < maxHealth;
    }

    public static double healed(double health, double maxHealth) {
        return Math.min(maxHealth, health + HEAL);
    }
}

package br.com.muxe.minigame.duels.game;

public final class LifeHearts {

    public static final double HEALTH_PER_LIFE = 2.0;
    public static final double STANDARD_HEALTH = 20.0;

    private static final String HEART = "❤";

    private LifeHearts() {
    }

    public static double health(int lives) {
        return Math.max(1, lives) * HEALTH_PER_LIFE;
    }

    public static String line(String format, String player, int left, int starting) {
        int filled = Math.max(0, Math.min(left, starting));
        return format.replace("{player}", player)
            .replace("{filled}", HEART.repeat(filled))
            .replace("{empty}", HEART.repeat(Math.max(0, starting - filled)));
    }
}

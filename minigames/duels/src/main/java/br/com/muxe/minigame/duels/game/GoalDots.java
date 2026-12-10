package br.com.muxe.minigame.duels.game;

public final class GoalDots {

    private static final String DOT = "⬤";

    private GoalDots() {
    }

    public static String line(String format, String color, char letter, int goals, int target) {
        int filled = Math.max(0, Math.min(goals, target));
        return format.replace("{color}", color)
            .replace("{letter}", String.valueOf(letter))
            .replace("{filled}", DOT.repeat(filled))
            .replace("{empty}", DOT.repeat(Math.max(0, target - filled)));
    }
}

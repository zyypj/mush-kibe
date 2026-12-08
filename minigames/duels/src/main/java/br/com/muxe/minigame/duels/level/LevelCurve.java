package br.com.muxe.minigame.duels.level;

public final class LevelCurve {

    public static final long BASE_COST = 500;
    public static final int TIER = 10;

    private LevelCurve() {
    }

    public static long cost(int level) {
        return BASE_COST * ((level + 1) / TIER + 1);
    }

    public static Progress of(long xp) {
        long left = Math.max(0, xp);
        int level = 0;
        while (left >= cost(level)) {
            left -= cost(level);
            level++;
        }
        return new Progress(level, left, cost(level));
    }

    public record Progress(int level, long into, long needed) {

        public double fraction() {
            return needed == 0 ? 0 : (double) into / needed;
        }
    }
}

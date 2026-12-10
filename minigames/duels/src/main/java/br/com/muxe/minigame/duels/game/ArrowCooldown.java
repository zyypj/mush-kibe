package br.com.muxe.minigame.duels.game;

public record ArrowCooldown(int ticks) {

    private static final int TICKS_PER_LEVEL = 20;

    public boolean enabled() {
        return ticks > 0;
    }

    public int level(int left) {
        return Math.max(0, left) / TICKS_PER_LEVEL;
    }

    public float progress(int left) {
        if (ticks <= 0) {
            return 0f;
        }
        return Math.max(0f, Math.min(1f, (float) left / ticks));
    }
}

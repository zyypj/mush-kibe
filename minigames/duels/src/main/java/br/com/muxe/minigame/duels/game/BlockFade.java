package br.com.muxe.minigame.duels.game;

public record BlockFade(int ticks) {

    public static final int NO_CRACK = -1;

    private static final int STEPS = 11;

    public boolean enabled() {
        return ticks > 0;
    }

    public int stage(int age) {
        return ticks <= 0 ? NO_CRACK : Math.min(STEPS - 2, age * STEPS / ticks - 1);
    }

    public boolean over(int age) {
        return age >= ticks;
    }
}

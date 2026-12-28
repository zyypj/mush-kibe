package br.com.muxe.minigame.duels.game.blocksumo;

public record ParticleRing(double radius) {

    private static final double DEGREES_PER_TICK = 18;

    public double x(int tick) {
        return Math.cos(Math.toRadians(tick * DEGREES_PER_TICK)) * radius;
    }

    public double z(int tick) {
        return Math.sin(Math.toRadians(tick * DEGREES_PER_TICK)) * radius;
    }
}

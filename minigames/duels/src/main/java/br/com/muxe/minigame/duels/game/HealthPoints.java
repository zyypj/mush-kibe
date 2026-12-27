package br.com.muxe.minigame.duels.game;

import br.com.muxe.minigame.duels.mode.FamilyRules.Points;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class HealthPoints {

    private static final double SMALLEST_HEALTH = 0.1;

    private final Points rules;
    private final int starting;
    private final Map<UUID, Integer> left = new HashMap<>();

    public HealthPoints(Points rules) {
        this.rules = rules;
        this.starting = Math.max(1, rules.starting());
    }

    public static boolean lands(int immunityTicks, int longestImmunityTicks) {
        return immunityTicks <= longestImmunityTicks / 2;
    }

    public int hit(UUID player) {
        return lose(player, rules.perHit());
    }

    public int fall(UUID player) {
        return lose(player, rules.perFall());
    }

    public int of(UUID player) {
        return left.getOrDefault(player, starting);
    }

    public boolean nextFallIsTheLast(UUID player) {
        return of(player) <= rules.perFall();
    }

    public double health(UUID player) {
        return Math.max(SMALLEST_HEALTH, LifeHearts.STANDARD_HEALTH * of(player) / starting);
    }

    private int lose(UUID player, int amount) {
        int remaining = Math.max(0, of(player) - amount);
        left.put(player, remaining);
        return remaining;
    }
}

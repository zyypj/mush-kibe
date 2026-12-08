package br.com.muxe.minigame.duels.game;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class Lives {

    private final int starting;
    private final Map<UUID, Integer> left = new HashMap<>();

    public Lives(int starting, Collection<UUID> players) {
        this.starting = Math.max(1, starting);
        players.forEach(player -> left.put(player, this.starting));
    }

    public int lose(UUID player) {
        int remaining = Math.max(0, of(player) - 1);
        left.put(player, remaining);
        return remaining;
    }

    public int of(UUID player) {
        return left.getOrDefault(player, starting);
    }

    public boolean lastLife(UUID player) {
        return of(player) <= 1;
    }
}

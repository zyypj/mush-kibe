package br.com.muxe.minigame.duels.game.blocksumo;

import java.util.Set;

public record ItemClock(int seconds) {

    private static final Set<Integer> WARNINGS = Set.of(15, 10, 5, 4, 3, 2, 1);

    public boolean enabled() {
        return seconds > 0;
    }

    public int left(int elapsed) {
        return enabled() ? seconds - elapsed % cycle() : 0;
    }

    public int untilDue(int elapsed) {
        return cycle() - elapsed % cycle();
    }

    public boolean due(int elapsed) {
        return enabled() && elapsed > 0 && elapsed % cycle() == 0;
    }

    public boolean warns(int elapsed) {
        return enabled() && !due(elapsed) && WARNINGS.contains(untilDue(elapsed));
    }

    private int cycle() {
        return seconds + 1;
    }
}

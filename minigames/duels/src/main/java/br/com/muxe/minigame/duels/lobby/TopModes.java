package br.com.muxe.minigame.duels.lobby;

import java.util.List;

public final class TopModes {

    private TopModes() {
    }

    public static String next(List<String> order, String current) {
        if (order.isEmpty()) {
            return current;
        }
        int index = order.indexOf(current);
        return order.get((index + 1) % order.size());
    }
}

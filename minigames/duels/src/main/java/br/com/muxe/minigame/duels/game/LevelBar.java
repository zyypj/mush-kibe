package br.com.muxe.minigame.duels.game;

import br.com.muxe.core.common.stats.domain.DuelsLevels;

public final class LevelBar {

    public static final int SIZE = 50;
    public static final String PIECE = "|";

    private LevelBar() {
    }

    public static String of(DuelsLevels.Progress progress) {
        int filled = (int) Math.min(SIZE, Math.floor(progress.fraction() * SIZE));
        return "&a" + PIECE.repeat(filled) + "&7" + PIECE.repeat(SIZE - filled);
    }
}

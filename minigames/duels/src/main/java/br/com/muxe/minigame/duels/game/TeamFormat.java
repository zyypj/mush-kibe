package br.com.muxe.minigame.duels.game;

import java.util.Collections;

public final class TeamFormat {

    private TeamFormat() {
    }

    public static String of(int teams, int teamSize) {
        return String.join("v", Collections.nCopies(Math.max(1, teams), String.valueOf(teamSize)));
    }
}

package br.com.muxe.minigame.duels.lobby.npc;

import br.com.muxe.minigame.api.lobby.npc.LobbyNpcs;
import java.util.function.Predicate;

public enum DuelsNpcAction {
    ALL_MODES,
    MISSIONS,
    STATISTICS,
    FAMILY,
    NONE;

    public static final String ALL_MODES_ACTION = "todos";
    public static final String MISSIONS_ACTION = "missoes";

    public static DuelsNpcAction of(String action, Predicate<String> families) {
        if (ALL_MODES_ACTION.equals(action)) {
            return ALL_MODES;
        }
        if (MISSIONS_ACTION.equals(action)) {
            return MISSIONS;
        }
        if (LobbyNpcs.PERSONAL_ACTION.equals(action)) {
            return STATISTICS;
        }
        return families.test(action) ? FAMILY : NONE;
    }
}

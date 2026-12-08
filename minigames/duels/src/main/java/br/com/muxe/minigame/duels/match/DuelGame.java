package br.com.muxe.minigame.duels.match;

import br.com.muxe.minigame.api.runtime.MatchRules;
import br.com.muxe.minigame.api.runtime.MatchRuntime;
import br.com.muxe.minigame.api.runtime.Minigame;
import br.com.muxe.minigame.duels.arena.DuelsArena;
import br.com.muxe.minigame.engine.arena.LoadedArena;

public final class DuelGame implements Minigame<DuelsArena, DuelMatch> {

    public static final String NAME_TAG_PREFIX = "mxdu";

    private final DuelServices services;

    public DuelGame(DuelServices services) {
        this.services = services;
    }

    public static MatchRules matchRules() {
        return MatchRules.defaults(NAME_TAG_PREFIX).respawning().withCrafting().breakingAnything();
    }

    @Override
    public String id() {
        return DuelMatch.GAME;
    }

    @Override
    public MatchRules rules() {
        return matchRules();
    }

    @Override
    public DuelsArena arena(LoadedArena loaded) {
        return DuelsArena.from(loaded);
    }

    @Override
    public DuelMatch open(MatchRuntime<DuelMatch> runtime, DuelsArena arena) {
        return new DuelMatch(runtime, services, arena);
    }
}

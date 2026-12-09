package br.com.muxe.core.common.stats.domain;

public record DuelsCounters(long games, long wins, long losses, long kills, long deaths, long objective, long winstreak, long bestWinstreak, long xp) {

    public static final DuelsCounters ZERO = new DuelsCounters(0, 0, 0, 0, 0, 0, 0, 0, 0);
}
